package kontrol;

import basisdata.BahanDAO;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import model.BahanBaku;

public class KontrolStok {

    private final BahanDAO bahanDAO;
    private final PusatPerubahan pusat;

    public KontrolStok(BahanDAO bahanDAO, PusatPerubahan pusat) {
        this.bahanDAO = bahanDAO;
        this.pusat = pusat;
    }

    public List<BahanBaku> daftar() {
        return bahanDAO.semua();
    }

    /** Bahan yang stoknya kurang dari minimum. */
    public List<BahanBaku> daftarBelanja() {
        List<BahanBaku> hasil = new ArrayList<BahanBaku>();
        for (BahanBaku b : bahanDAO.semua()) {
            if (b.isMenipis()) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public void masuk(int idPengguna, String kodeBahan, BigDecimal jumlah, int hargaTotal) {
        if (jumlah == null || jumlah.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        bahanDAO.catatMasuk(kodeBahan, jumlah, hargaTotal, idPengguna);
        pusat.umumkan(PusatPerubahan.Topik.STOK);
    }

    public void keluar(int idPengguna, String kodeBahan, BigDecimal jumlah) {
        if (jumlah == null || jumlah.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        bahanDAO.catatKeluar(kodeBahan, jumlah, idPengguna);
        pusat.umumkan(PusatPerubahan.Topik.STOK);
    }
}
