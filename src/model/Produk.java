package model;

public class Produk {

    private final String kode;
    private final String nama;
    private final String kategori;
    private final int harga;
    private final boolean aktif;
    private final int stok;
    private final byte[] gambar; // JPEG kecil; null bila belum ada foto

    public Produk(String kode, String nama, String kategori, int harga, boolean aktif, int stok, byte[] gambar) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.aktif = aktif;
        this.stok = stok;
        this.gambar = gambar;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public int getHarga() { return harga; }
    public boolean isAktif() { return aktif; }
    public int getStok() { return stok; }
    public byte[] getGambar() { return gambar; }

    /** Stok 0 atau kurang berarti Habis. */
    public boolean isHabis() {
        return stok <= 0;
    }
}
