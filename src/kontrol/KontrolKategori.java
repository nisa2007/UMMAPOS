package kontrol;

import basisdata.KategoriDAO;
import java.util.List;
import model.Kategori;

/** Pengelolaan kategori menu dan ikonnya (khusus pemilik). */
public class KontrolKategori {

    private static final int PANJANG_MAKS = 20; // sama dengan kolom produk.kategori

    private final KategoriDAO dao;
    private final PusatPerubahan pusat;

    public KontrolKategori(KategoriDAO dao, PusatPerubahan pusat) {
        this.dao = dao;
        this.pusat = pusat;
    }

    public List<Kategori> semua() {
        return dao.semua();
    }

    public void tambah(String nama, String ikon, byte[] gambar) {
        String n = periksaNama(nama);
        dao.tambah(n, periksaIkon(ikon), gambar);
        pusat.umumkan(PusatPerubahan.Topik.MENU);
    }

    public void ubah(String namaLama, String namaBaru, String ikon, byte[] gambar) {
        String n = periksaNama(namaBaru);
        dao.ubah(namaLama, n, periksaIkon(ikon), gambar);
        pusat.umumkan(PusatPerubahan.Topik.MENU);
        pusat.umumkan(PusatPerubahan.Topik.PROMO_HARIAN);
    }

    public void hapus(String nama) {
        dao.hapus(nama);
        pusat.umumkan(PusatPerubahan.Topik.MENU);
    }

    private static String periksaNama(String nama) {
        String n = nama == null ? "" : nama.trim();
        if (n.isEmpty()) {
            throw new IllegalArgumentException("Nama kategori wajib diisi");
        }
        if (n.length() > PANJANG_MAKS) {
            throw new IllegalArgumentException("Nama kategori maksimal " + PANJANG_MAKS + " karakter");
        }
        if (n.equalsIgnoreCase("Semua")) {
            throw new IllegalArgumentException("\"Semua\" dipakai untuk menampilkan seluruh menu, pilih nama lain");
        }
        return n;
    }

    private static String periksaIkon(String ikon) {
        if (ikon != null && !Kategori.ikonValid(ikon)) {
            throw new IllegalArgumentException("Ikon bawaan tidak dikenal");
        }
        return ikon;
    }
}
