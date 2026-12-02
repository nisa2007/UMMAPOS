package basisdata;

import java.util.List;
import model.Pelanggan;
import model.RingkasanPelanggan;

public interface PelangganDAO {

    /** Cari berdasarkan sebagian nama atau sebagian nomor HP. */
    List<Pelanggan> cari(String kata);

    Pelanggan cariByNoHp(String noHp);

    /** @throws IllegalArgumentException bila nomor HP sudah terdaftar. */
    Pelanggan tambah(String nama, String noHp);

    /** @throws IllegalArgumentException bila nomor HP dipakai pelanggan lain. */
    void ubah(int id, String nama, String noHp);

    /** Daftar pelanggan lengkap dengan jumlah struk. Kata kosong = semua pelanggan. */
    List<RingkasanPelanggan> ringkasan(String kata);
}
