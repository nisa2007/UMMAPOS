package basisdata;

import java.util.List;
import model.Kategori;

public interface KategoriDAO {

    /** Semua kategori: yang tersimpan di tabel kategori ditambah yang dipakai menu. Urut abjad. */
    List<Kategori> semua();

    /** @throws IllegalArgumentException bila nama sudah ada. */
    void tambah(String nama, String ikon, byte[] gambar);

    /**
     * Mengubah nama, ikon, dan gambar. Bila nama berubah, semua menu dan promo harian
     * yang memakai kategori itu ikut diperbarui dalam satu transaksi database.
     *
     * @throws IllegalArgumentException bila nama baru bentrok dengan kategori lain
     */
    void ubah(String namaLama, String namaBaru, String ikon, byte[] gambar);

    /** @throws IllegalArgumentException bila masih ada menu di kategori itu. */
    void hapus(String nama);
}
