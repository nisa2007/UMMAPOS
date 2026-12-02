package model;

/** Kategori menu beserta ikonnya: ikon bawaan (kode), atau gambar sendiri yang diunggah. */
public class Kategori {

    /** Kode ikon bawaan dan labelnya (urutan sama). */
    public static final String[] IKON = {"dimsum", "kebab", "minuman", "kue", "nasi", "mie", "gorengan", "camilan"};
    public static final String[] LABEL = {"Dimsum", "Kebab / Sate", "Minuman", "Kue & Roti", "Nasi", "Mie", "Gorengan", "Camilan"};

    private final String nama;
    private final String ikon;     // kode ikon bawaan, null = otomatis sesuai nama
    private final byte[] gambar;   // PNG kecil; bila ada, dipakai menggantikan ikon bawaan
    private final int jumlahMenu;

    public Kategori(String nama, String ikon, byte[] gambar, int jumlahMenu) {
        this.nama = nama;
        this.ikon = ikon;
        this.gambar = gambar;
        this.jumlahMenu = jumlahMenu;
    }

    public String getNama() { return nama; }
    public String getIkon() { return ikon; }
    public byte[] getGambar() { return gambar; }
    public int getJumlahMenu() { return jumlahMenu; }

    public boolean adaGambar() {
        return gambar != null && gambar.length > 0;
    }

    /** Ikon yang benar-benar dipakai: pilihan pemilik, atau ditebak dari nama kategori. */
    public String ikonEfektif() {
        return ikonValid(ikon) ? ikon : tebakIkon(nama);
    }

    public static boolean ikonValid(String kode) {
        if (kode == null) {
            return false;
        }
        for (String k : IKON) {
            if (k.equals(kode)) {
                return true;
            }
        }
        return false;
    }

    public static String labelIkon(String kode) {
        for (int i = 0; i < IKON.length; i++) {
            if (IKON[i].equals(kode)) {
                return LABEL[i];
            }
        }
        return "Otomatis";
    }

    public static String tebakIkon(String nama) {
        String n = nama == null ? "" : nama.toLowerCase();
        if (n.contains("dimsum") || n.contains("siomay") || n.contains("dumpling")) {
            return "dimsum";
        }
        if (n.contains("kebab") || n.contains("sate") || n.contains("sosis")) {
            return "kebab";
        }
        if (n.contains("minum") || n.equals("es") || n.startsWith("es ") || n.contains("jus")
                || n.contains("teh") || n.contains("kopi")) {
            return "minuman";
        }
        if (n.contains("kue") || n.contains("roti") || n.contains("cake") || n.contains("donat")) {
            return "kue";
        }
        if (n.contains("nasi")) {
            return "nasi";
        }
        if (n.contains("mie") || n.contains("bakmi") || n.contains("bakso")) {
            return "mie";
        }
        if (n.contains("goreng") || n.contains("ayam")) {
            return "gorengan";
        }
        return "camilan";
    }
}
