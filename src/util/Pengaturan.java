package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Membaca config.properties di folder kerja (bila ada). Dipakai untuk pengaturan struk. */
public final class Pengaturan {

    private static final Properties P = new Properties();

    static {
        try (InputStream in = new FileInputStream("config.properties")) {
            P.load(in);
        } catch (IOException e) {
            // tanpa berkas: pakai nilai bawaan
        }
    }

    private Pengaturan() {
    }

    public static String teks(String kunci, String bawaan) {
        String v = P.getProperty(kunci);
        return v == null || v.trim().isEmpty() ? bawaan : v.trim();
    }

    public static int angka(String kunci, int bawaan) {
        try {
            return Integer.parseInt(P.getProperty(kunci, "").trim());
        } catch (NumberFormatException e) {
            return bawaan;
        }
    }
}
