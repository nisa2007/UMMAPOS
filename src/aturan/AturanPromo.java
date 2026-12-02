package aturan;

/** Aturan bisnis promo loyalitas. Ubah angka di sini bila promo berubah. */
public final class AturanPromo {

    private final int syarat;
    private final String hadiah;

    public AturanPromo(int syarat, String hadiah) {
        this.syarat = syarat;
        this.hadiah = hadiah;
    }

    /** 10 struk = 1 dimsum gratis. */
    public static AturanPromo standar() {
        return new AturanPromo(10, "Dimsum gratis");
    }

    public int getSyarat() { return syarat; }
    public String getHadiah() { return hadiah; }

    public boolean layak(int jumlahStruk) {
        return jumlahStruk >= syarat;
    }
}
