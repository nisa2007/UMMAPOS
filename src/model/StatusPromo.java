package model;

public class StatusPromo {

    private final Pelanggan pelanggan;
    private final int jumlahStruk; // struk yang BELUM diklaim
    private final int syarat;

    public StatusPromo(Pelanggan pelanggan, int jumlahStruk, int syarat) {
        this.pelanggan = pelanggan;
        this.jumlahStruk = jumlahStruk;
        this.syarat = syarat;
    }

    public Pelanggan getPelanggan() { return pelanggan; }
    public int getJumlahStruk() { return jumlahStruk; }
    public int getSyarat() { return syarat; }

    public boolean isLayak() {
        return jumlahStruk >= syarat;
    }
}
