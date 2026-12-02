package basisdata;

import java.util.List;
import model.KlaimPromo;

public interface PromoDAO {

    /** Jumlah struk pelanggan yang belum dipakai untuk klaim. */
    int hitungStrukBelumKlaim(int idPelanggan);

    /**
     * Mencatat klaim dan menandai struk tertua sebanyak "syarat".
     *
     * @return false bila struk belum cukup
     */
    boolean klaim(int idPelanggan, int idPengguna, int syarat, String hadiah);

    List<KlaimPromo> riwayat(int idPelanggan);
}
