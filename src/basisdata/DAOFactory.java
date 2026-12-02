package basisdata;

import basisdata.mysql.BahanDAOMySQL;
import basisdata.mysql.KategoriDAOMySQL;
import basisdata.mysql.LaporanDAOMySQL;
import basisdata.mysql.PelangganDAOMySQL;
import basisdata.mysql.PenggunaDAOMySQL;
import basisdata.mysql.ProdukDAOMySQL;
import basisdata.mysql.PromoDAOMySQL;
import basisdata.mysql.PromoHarianDAOMySQL;
import basisdata.mysql.TransaksiDAOMySQL;

/**
 * Pabrik DAO: satu-satunya tempat yang tahu implementasi MySQL.
 * Kelas kontrol hanya mengenal antarmuka (PenggunaDAO, ProdukDAO, dst.),
 * jadi mengganti database cukup mengubah isi kelas ini.
 */
public final class DAOFactory {

    private DAOFactory() {
    }

    public static PenggunaDAO buatPenggunaDAO() { return new PenggunaDAOMySQL(); }
    public static ProdukDAO buatProdukDAO() { return new ProdukDAOMySQL(); }
    public static PelangganDAO buatPelangganDAO() { return new PelangganDAOMySQL(); }
    public static TransaksiDAO buatTransaksiDAO() { return new TransaksiDAOMySQL(); }
    public static PromoDAO buatPromoDAO() { return new PromoDAOMySQL(); }
    public static PromoHarianDAO buatPromoHarianDAO() { return new PromoHarianDAOMySQL(); }
    public static KategoriDAO buatKategoriDAO() { return new KategoriDAOMySQL(); }
    public static BahanDAO buatBahanDAO() { return new BahanDAOMySQL(); }
    public static LaporanDAO buatLaporanDAO() { return new LaporanDAOMySQL(); }
}
