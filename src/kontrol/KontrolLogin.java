package kontrol;

import basisdata.PenggunaDAO;
import model.Pengguna;

public class KontrolLogin {

    private final PenggunaDAO penggunaDAO;

    public KontrolLogin(PenggunaDAO penggunaDAO) {
        this.penggunaDAO = penggunaDAO;
    }

    /** @throws IllegalArgumentException bila isian kosong atau login salah. */
    public Pengguna masuk(String username, String sandi) {
        if (username == null || username.trim().isEmpty() || sandi == null || sandi.isEmpty()) {
            throw new IllegalArgumentException("Username dan sandi wajib diisi");
        }
        Pengguna p = penggunaDAO.cariBerdasarkanLogin(username.trim(), sandi);
        if (p == null) {
            throw new IllegalArgumentException("Username atau sandi salah");
        }
        return p;
    }
}
