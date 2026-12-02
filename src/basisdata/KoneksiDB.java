package basisdata;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pola SINGLETON: satu pengaturan koneksi untuk seluruh aplikasi.
 * Bila ada file config.properties di folder kerja, isinya dipakai
 * (kunci: db.url, db.user, db.password), sehingga sandi tidak ditulis di kode.
 */
public final class KoneksiDB {

    private static final KoneksiDB INSTANCE = new KoneksiDB();

    private String url = "jdbc:mysql://localhost:3306/ummapos?serverTimezone=Asia/Jakarta";
    private String pengguna = "root";
    private String sandi = "";

    private KoneksiDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Connector/J belum ditambahkan; ujiKoneksi() akan melaporkannya.
        }
        muatBerkas();
    }

    public static KoneksiDB getInstance() {
        return INSTANCE;
    }

    private void muatBerkas() {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream("config.properties")) {
            p.load(in);
            url = p.getProperty("db.url", url);
            pengguna = p.getProperty("db.user", pengguna);
            sandi = p.getProperty("db.password", sandi);
        } catch (IOException e) {
            // tidak ada berkas: pakai nilai bawaan
        }
    }

    public synchronized void atur(String url, String pengguna, String sandi) {
        this.url = url;
        this.pengguna = pengguna;
        this.sandi = sandi;
    }

    public synchronized Connection getKoneksi() throws SQLException {
        return DriverManager.getConnection(url, pengguna, sandi);
    }

    public boolean ujiKoneksi() {
        try (Connection c = getKoneksi()) {
            return c.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }
}
