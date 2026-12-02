package model;

/** Pelanggan beserta jumlah struk yang belum diklaim dan jumlah klaim yang pernah dilakukan. */
public class RingkasanPelanggan {

    private final Pelanggan pelanggan;
    private final int strukAktif;
    private final int jumlahKlaim;

    public RingkasanPelanggan(Pelanggan pelanggan, int strukAktif, int jumlahKlaim) {
        this.pelanggan = pelanggan;
        this.strukAktif = strukAktif;
        this.jumlahKlaim = jumlahKlaim;
    }

    public Pelanggan getPelanggan() { return pelanggan; }
    public int getStrukAktif() { return strukAktif; }
    public int getJumlahKlaim() { return jumlahKlaim; }
}
