package model;

/** Cara pelanggan membayar. Kode disimpan di database; label ditampilkan di layar dan struk. */
public enum MetodeBayar {

    TUNAI("Tunai"),
    QRIS("QRIS"),
    TRANSFER("Transfer");

    private final String label;

    MetodeBayar(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Dari kode database; nilai tak dikenal dianggap TUNAI. */
    public static MetodeBayar dari(String kode) {
        for (MetodeBayar m : values()) {
            if (m.name().equalsIgnoreCase(kode)) {
                return m;
            }
        }
        return TUNAI;
    }
}
