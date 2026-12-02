package util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Pemformat dan pengurai angka, rupiah, dan tanggal untuk seluruh aplikasi. */
public final class Format {

    private static final Locale ID = new Locale("id", "ID");
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TGL_JAM = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Format() {
    }

    public static String rupiah(long nilai) {
        return "Rp " + NumberFormat.getIntegerInstance(ID).format(nilai);
    }

    /** Angka dengan pemisah ribuan tanpa awalan Rp, contoh 10.000. */
    public static String ribuan(long nilai) {
        return NumberFormat.getIntegerInstance(ID).format(nilai);
    }

    /** 90.00 menjadi "90", 2.50 menjadi "2.5". */
    public static String angka(BigDecimal nilai) {
        BigDecimal b = nilai.stripTrailingZeros();
        if (b.scale() < 0) {
            b = b.setScale(0);
        }
        return b.toPlainString();
    }

    public static String tanggal(LocalDate t) {
        return TGL.format(t);
    }

    public static String tanggalJam(LocalDateTime t) {
        return TGL_JAM.format(t);
    }

    public static LocalDate parseTanggal(String teks) {
        try {
            return LocalDate.parse(teks.trim(), TGL);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus dd/mm/yyyy, contoh 29/11/2026");
        }
    }

    public static BigDecimal parseDesimal(String teks) {
        BigDecimal b;
        try {
            b = new BigDecimal(teks.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Jumlah harus berupa angka, contoh 2,5");
        }
        if (b.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        return b;
    }

    /** Kosong dianggap 0. */
    public static int parseBulat(String teks, String namaIsian) {
        String t = teks == null ? "" : teks.trim().replace(".", "");
        if (t.isEmpty()) {
            return 0;
        }
        try {
            int n = Integer.parseInt(t);
            if (n < 0) {
                throw new IllegalArgumentException(namaIsian + " tidak boleh negatif");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaIsian + " harus berupa angka bulat");
        }
    }

    public static String inisial(String nama) {
        String[] kata = nama.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kata.length && sb.length() < 2; i++) {
            if (!kata[i].isEmpty()) {
                sb.append(Character.toUpperCase(kata[i].charAt(0)));
            }
        }
        return sb.length() == 0 ? "?" : sb.toString();
    }
}
