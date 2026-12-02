package basisdata;

import model.Pengguna;

public interface PenggunaDAO {

    /** @return pengguna bila username dan sandi cocok, selain itu null. */
    Pengguna cariBerdasarkanLogin(String username, String sandi);
}
