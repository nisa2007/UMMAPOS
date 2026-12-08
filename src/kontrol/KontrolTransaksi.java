package kontrol;

import basisdata.PelangganDAO;
import basisdata.ProdukDAO;
import basisdata.TransaksiDAO;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import model.ItemKeranjang;
import model.MetodeBayar;
import model.Pelanggan;
import model.Pengguna;
import model.PotonganPromo;
import model.Produk;
import model.Transaksi;
import util.Format;

public class KontrolTransaksi {

    private final Pengguna pengguna;
    private final ProdukDAO produkDAO;
    private final PelangganDAO pelangganDAO;
    private final TransaksiDAO transaksiDAO;
    private final KontrolPromoHarian promoHarian;
    private final PusatPerubahan pusat;

    private final Map<String, ItemKeranjang> keranjang = new LinkedHashMap<String, ItemKeranjang>();
    private Pelanggan pelanggan;
    private MetodeBayar metode = MetodeBayar.TUNAI;
    private Integer uangDiterima; // null = uang pas

    public KontrolTransaksi(Pengguna pengguna, ProdukDAO produkDAO, PelangganDAO pelangganDAO,
            TransaksiDAO transaksiDAO, KontrolPromoHarian promoHarian, PusatPerubahan pusat) {
        this.promoHarian = promoHarian;
        this.pengguna = pengguna;
        this.produkDAO = produkDAO;
        this.pelangganDAO = pelangganDAO;
        this.transaksiDAO = transaksiDAO;
        this.pusat = pusat;
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    // ---------- menu ----------
    /**
     * Memuat menu aktif terbaru. Item di keranjang disegarkan (harga, stok) dan item yang
     * menunya sudah dinonaktifkan dibuang dari keranjang.
     */
    public List<Produk> daftarProduk() {
        List<Produk> daftar = produkDAO.semuaAktif();
        Set<String> aktif = new HashSet<String>();
        for (Produk p : daftar) {
            aktif.add(p.getKode());
            ItemKeranjang it = keranjang.get(p.getKode());
            if (it != null) {
                keranjang.put(p.getKode(), new ItemKeranjang(p, it.getJumlah()));
            }
        }
        keranjang.keySet().retainAll(aktif);
        return daftar;
    }

    // ---------- keranjang ----------
    /** @throws IllegalStateException bila stok menu tidak mencukupi. */
    public void tambah(Produk p) {
        ItemKeranjang it = keranjang.get(p.getKode());
        int diminta = (it == null ? 0 : it.getJumlah()) + 1;
        periksaStok(p, diminta);
        if (it == null) {
            keranjang.put(p.getKode(), new ItemKeranjang(p, 1));
        } else {
            it.setJumlah(diminta);
        }
    }

    /** jumlah 0 atau kurang menghapus item dari keranjang. */
    public void ubahJumlah(String kodeProduk, int jumlah) {
        ItemKeranjang it = keranjang.get(kodeProduk);
        if (it == null) {
            return;
        }
        if (jumlah <= 0) {
            keranjang.remove(kodeProduk);
        } else {
            periksaStok(it.getProduk(), jumlah);
            it.setJumlah(jumlah);
        }
    }

    private static void periksaStok(Produk p, int diminta) {
        if (diminta > p.getStok()) {
            throw new IllegalStateException(p.getStok() <= 0
                    ? p.getNama() + " sudah habis"
                    : "Stok " + p.getNama() + " hanya " + p.getStok() + " porsi");
        }
    }

    public int jumlahDiKeranjang(String kodeProduk) {
        ItemKeranjang it = keranjang.get(kodeProduk);
        return it == null ? 0 : it.getJumlah();
    }

    public List<ItemKeranjang> getKeranjang() {
        return new ArrayList<ItemKeranjang>(keranjang.values());
    }

    public int jumlahItem() {
        int n = 0;
        for (ItemKeranjang it : keranjang.values()) {
            n += it.getJumlah();
        }
        return n;
    }

    /** Jumlah harga semua item sebelum potongan. */
    public int getSubtotal() {
        int total = 0;
        for (ItemKeranjang it : keranjang.values()) {
            total += it.getSubtotal();
        }
        return total;
    }

    /**
     * Promo harian terbaik untuk isi keranjang hari ini, atau null bila tidak ada.
     * Hanya untuk tampilan: bila basis data gagal dibaca, dianggap tidak ada promo.
     */
    public PotonganPromo getPotongan() {
        if (keranjang.isEmpty()) {
            return null;
        }
        try {
            return promoHarian.terbaik(getKeranjang(), LocalDate.now().getDayOfWeek());
        } catch (RuntimeException e) {
            return null;
        }
    }

    public int getDiskon() {
        PotonganPromo p = getPotongan();
        return p == null ? 0 : p.getJumlah();
    }

    /** Jumlah yang harus dibayar pelanggan (sudah dipotong promo). */
    public int getTotal() {
        return Math.max(0, getSubtotal() - getDiskon());
    }

    // ---------- pembayaran ----------
    public MetodeBayar getMetode() {
        return metode;
    }

    public void setMetode(MetodeBayar metode) {
        this.metode = metode == null ? MetodeBayar.TUNAI : metode;
        if (this.metode != MetodeBayar.TUNAI) {
            uangDiterima = null;
        }
    }

    /** Uang yang diterima dari pelanggan (tunai). null berarti uang pas. */
    public void setUangDiterima(Integer uang) {
        this.uangDiterima = uang;
    }

    public Integer getUangDiterima() {
        return uangDiterima;
    }

    public boolean isKosong() {
        return keranjang.isEmpty();
    }

    /** Dipakai tombol Batal: mengosongkan keranjang dan pelanggan terpilih. */
    public void batal() {
        keranjang.clear();
        pelanggan = null;
        metode = MetodeBayar.TUNAI;
        uangDiterima = null;
    }

    // ---------- pelanggan ----------
    public List<Pelanggan> cariPelanggan(String kata) {
        return pelangganDAO.cari(kata.trim());
    }

    public Pelanggan daftarkanPelanggan(String nama, String noHp) {
        String n = nama == null ? "" : nama.trim();
        String hp = noHp == null ? "" : noHp.replaceAll("[\\s-]", "");
        if (n.isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi");
        }
        if (!hp.matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException("No. HP harus 8 sampai 15 angka, contoh 081234567890");
        }
        Pelanggan baru = pelangganDAO.tambah(n, hp);
        pusat.umumkan(PusatPerubahan.Topik.PELANGGAN);
        return baru;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    // ---------- simpan ----------
    /** Menyimpan transaksi; struk pelanggan bertambah otomatis di sisi DAO. */
    public Transaksi simpan() {
        if (keranjang.isEmpty()) {
            throw new IllegalStateException("Pesanan masih kosong");
        }
        // Promo dihitung ulang langsung dari basis data saat menyimpan (aturan terbaru), tanpa menelan galat.
        List<ItemKeranjang> item = getKeranjang();
        PotonganPromo promo = promoHarian.terbaik(item, LocalDate.now().getDayOfWeek());
        int diskon = promo == null ? 0 : promo.getJumlah();
        int total = Math.max(0, getSubtotal() - diskon);

        // tunai: kosong = uang pas; bila diisi harus cukup. QRIS dan transfer tidak memakai uang diterima.
        Integer uang = null;
        if (metode == MetodeBayar.TUNAI) {
            uang = uangDiterima == null ? total : uangDiterima;
            if (uang < total) {
                throw new IllegalStateException("Uang diterima kurang " + Format.rupiah(total - uang));
            }
        }
        Transaksi t = new Transaksi(pelanggan == null ? null : pelanggan.getId(), pengguna.getId(), item,
                diskon, promo == null ? null : promo.getNama(), metode, uang);
        t.setId(transaksiDAO.simpan(t));
        keranjang.clear();
        pelanggan = null;
        metode = MetodeBayar.TUNAI;
        uangDiterima = null;
        pusat.umumkan(PusatPerubahan.Topik.TRANSAKSI);
        pusat.umumkan(PusatPerubahan.Topik.MENU); // stok menu berkurang
        if (t.getIdPelanggan() != null) {
            pusat.umumkan(PusatPerubahan.Topik.PROMO);
        }
        return t;
    }
}
