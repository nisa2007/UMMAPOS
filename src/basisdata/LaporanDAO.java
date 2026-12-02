package basisdata;

import java.time.LocalDate;
import java.util.List;
import model.ProdukTerlaris;
import model.RingkasanLaporan;

public interface LaporanDAO {

    RingkasanLaporan ringkasan(LocalDate dari, LocalDate sampai);

    List<ProdukTerlaris> terlaris(LocalDate dari, LocalDate sampai, int batas);
}
