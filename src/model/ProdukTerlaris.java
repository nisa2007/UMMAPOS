package model;

public class ProdukTerlaris {

    private final String nama;
    private final int jumlah;

    public ProdukTerlaris(String nama, int jumlah) {
        this.nama = nama;
        this.jumlah = jumlah;
    }

    public String getNama() { return nama; }
    public int getJumlah() { return jumlah; }
}
