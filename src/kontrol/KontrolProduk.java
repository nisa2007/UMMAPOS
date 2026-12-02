package kontrol;

import basisdata.ProdukDAO;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import model.Produk;

/** Pengelolaan daftar menu dan harga (khusus pemilik). */
public class KontrolProduk {

    private final ProdukDAO dao;
    private final PusatPerubahan pusat;

    public KontrolProduk(ProdukDAO dao, PusatPerubahan pusat) {
        this.dao = dao;
        this.pusat = pusat;
    }

    public List<Produk> semua() {
        return dao.semua();
    }

    public List<String> kategori() {
        TreeSet<String> k = new TreeSet<String>();
        for (Produk p : dao.semua()) {
            k.add(p.getKategori());
        }
        return new ArrayList<String>(k);
    }

    public Produk tambah(String nama, String kategori, int harga, int stok, byte[] gambar) {
        List<Produk> ada = dao.semua();
        String n = periksaNama(nama, null, ada);
        String k = periksaKategori(kategori);
        periksaHarga(harga);
        periksaStok(stok);
        Produk p = new Produk(buatKode(k, ada), n, k, harga, true, stok, gambar);
        dao.tambah(p);
        pusat.umumkan(PusatPerubahan.Topik.MENU);
        return p;
    }

    public void ubah(String kode, String nama, String kategori, int harga, int stok) {
        String n = periksaNama(nama, kode, dao.semua());
        String k = periksaKategori(kategori);
        periksaHarga(harga);
        periksaStok(stok);
        dao.ubah(new Produk(kode, n, k, harga, true, stok, null));
        pusat.umumkan(PusatPerubahan.Topik.MENU);
    }

    /** Mengganti foto menu; null menghapus foto. */
    public void setGambar(String kode, byte[] gambar) {
        dao.setGambar(kode, gambar);
        pusat.umumkan(PusatPerubahan.Topik.MENU);
    }

    /** Menambah stok hasil produksi baru. */
    public void tambahStok(String kode, int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tambahan stok harus lebih dari 0");
        }
        dao.tambahStok(kode, jumlah);
        pusat.umumkan(PusatPerubahan.Topik.MENU);
    }

    /** Menu tidak dihapus karena sudah tercatat di riwayat transaksi; cukup dinonaktifkan. */
    public void setAktif(String kode, boolean aktif) {
        dao.setAktif(kode, aktif);
        pusat.umumkan(PusatPerubahan.Topik.MENU);
    }

    // ---------- pemeriksaan ----------
    private static String periksaNama(String nama, String kodeDiabaikan, List<Produk> ada) {
        String n = nama == null ? "" : nama.trim();
        if (n.isEmpty()) {
            throw new IllegalArgumentException("Nama menu wajib diisi");
        }
        for (Produk p : ada) {
            if (p.getNama().equalsIgnoreCase(n) && !p.getKode().equals(kodeDiabaikan)) {
                throw new IllegalArgumentException("Menu \"" + n + "\" sudah ada");
            }
        }
        return n;
    }

    private static String periksaKategori(String kategori) {
        String k = kategori == null ? "" : kategori.trim();
        if (k.isEmpty()) {
            throw new IllegalArgumentException("Kategori wajib diisi");
        }
        return k;
    }

    private static void periksaStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
    }

    private static void periksaHarga(int harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0");
        }
    }

    // ---------- kode menu otomatis: DM-001, KB-001, dst. ----------
    static String awalan(String kategori) {
        if ("Dimsum".equalsIgnoreCase(kategori)) {
            return "DM";
        }
        if ("Kebab".equalsIgnoreCase(kategori)) {
            return "KB";
        }
        StringBuilder sb = new StringBuilder();
        for (char ch : kategori.toUpperCase().toCharArray()) {
            if (Character.isLetter(ch) && sb.length() < 2) {
                sb.append(ch);
            }
        }
        while (sb.length() < 2) {
            sb.append('X');
        }
        return sb.toString();
    }

    static String buatKode(String kategori, List<Produk> ada) {
        String awalan = awalan(kategori) + "-";
        int maks = 0;
        for (Produk p : ada) {
            if (p.getKode().startsWith(awalan)) {
                try {
                    maks = Math.max(maks, Integer.parseInt(p.getKode().substring(awalan.length())));
                } catch (NumberFormatException e) {
                    // kode dengan format lain diabaikan
                }
            }
        }
        return String.format("%s%03d", awalan, maks + 1);
    }
}
