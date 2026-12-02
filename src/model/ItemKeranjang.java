package model;

public class ItemKeranjang {

    private final Produk produk;
    private int jumlah;

    public ItemKeranjang(Produk produk, int jumlah) {
        this.produk = produk;
        this.jumlah = jumlah;
    }

    public Produk getProduk() { return produk; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }

    public int getSubtotal() {
        return produk.getHarga() * jumlah;
    }
}
