package basisdata;

import java.util.List;
import model.PromoHarian;

public interface PromoHarianDAO {

    List<PromoHarian> semua();

    void tambah(PromoHarian promo);

    void ubah(PromoHarian promo);

    void setAktif(int id, boolean aktif);

    void hapus(int id);
}
