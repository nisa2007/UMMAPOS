package model;

/** Promo yang sedang dipakai pada sebuah pesanan beserta besar potongannya. */
public class PotonganPromo {

    private final String nama;
    private final int jumlah;

    public PotonganPromo(String nama, int jumlah) {
        this.nama = nama;
        this.jumlah = jumlah;
    }

    public String getNama() { return nama; }
    public int getJumlah() { return jumlah; }
}
