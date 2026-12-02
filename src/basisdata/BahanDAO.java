package basisdata;

import java.math.BigDecimal;
import java.util.List;
import model.BahanBaku;

public interface BahanDAO {

    List<BahanBaku> semua();

    /** Tambah stok, catat mutasi MASUK dan catat pembelian. */
    void catatMasuk(String kodeBahan, BigDecimal jumlah, int hargaTotal, int idPengguna);

    /**
     * Kurangi stok dan catat mutasi KELUAR.
     *
     * @throws IllegalArgumentException bila stok tidak cukup
     */
    void catatKeluar(String kodeBahan, BigDecimal jumlah, int idPengguna);
}
