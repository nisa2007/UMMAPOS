package basisdata;

import java.util.List;
import model.Produk;

public interface ProdukDAO {

    /** Hanya menu yang aktif (dipakai layar Transaksi). */
    List<Produk> semuaAktif();

    /** Semua menu termasuk yang nonaktif (dipakai layar Menu). */
    List<Produk> semua();

    /** Menambah menu baru lengkap dengan stok awal dan foto (boleh null). */
    void tambah(Produk produk);

    /** Mengubah nama, kategori, harga, dan stok. Kode dan foto tidak berubah. */
    void ubah(Produk produk);

    void setAktif(String kode, boolean aktif);

    /** Mengganti foto; null menghapus foto. */
    void setGambar(String kode, byte[] gambar);

    /** Menambah stok sebanyak jumlah porsi. */
    void tambahStok(String kode, int jumlah);
}
