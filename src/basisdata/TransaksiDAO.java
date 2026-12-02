package basisdata;

import model.Transaksi;

public interface TransaksiDAO {

    /**
     * Menyimpan transaksi, detailnya, dan struk (bila ada pelanggan)
     * dalam SATU transaksi database.
     *
     * @return id transaksi baru
     */
    int simpan(Transaksi transaksi);
}
