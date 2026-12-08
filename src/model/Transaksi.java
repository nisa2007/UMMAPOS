package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Transaksi {

    private int id;
    private final Integer idPelanggan; // null = tanpa pelanggan, tidak menghasilkan struk promo
    private final int idPengguna;
    private final LocalDateTime waktu;
    private final List<ItemKeranjang> item;
    private final int diskon;
    private final String namaPromo;
    private final MetodeBayar metode;
    private final Integer uangDiterima; // hanya untuk TUNAI

    public Transaksi(Integer idPelanggan, int idPengguna, List<ItemKeranjang> item) {
        this(idPelanggan, idPengguna, item, 0, null);
    }

    public Transaksi(Integer idPelanggan, int idPengguna, List<ItemKeranjang> item, int diskon, String namaPromo) {
        this(idPelanggan, idPengguna, item, diskon, namaPromo, MetodeBayar.TUNAI, null);
    }

    public Transaksi(Integer idPelanggan, int idPengguna, List<ItemKeranjang> item, int diskon, String namaPromo,
            MetodeBayar metode, Integer uangDiterima) {
        this.metode = metode == null ? MetodeBayar.TUNAI : metode;
        this.uangDiterima = this.metode == MetodeBayar.TUNAI ? uangDiterima : null;
        this.diskon = diskon;
        this.namaPromo = namaPromo;
        this.idPelanggan = idPelanggan;
        this.idPengguna = idPengguna;
        this.waktu = LocalDateTime.now().withNano(0);
        this.item = new ArrayList<ItemKeranjang>(item);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getIdPelanggan() { return idPelanggan; }
    public int getIdPengguna() { return idPengguna; }
    public LocalDateTime getWaktu() { return waktu; }

    public List<ItemKeranjang> getItem() {
        return Collections.unmodifiableList(item);
    }

    public MetodeBayar getMetode() { return metode; }
    public Integer getUangDiterima() { return uangDiterima; }

    /** Kembalian untuk pembayaran tunai; 0 untuk metode lain atau bila uang pas. */
    public int getKembalian() {
        return uangDiterima == null ? 0 : Math.max(0, uangDiterima - getTotal());
    }

    public int getDiskon() { return diskon; }
    public String getNamaPromo() { return namaPromo; }

    /** Jumlah harga semua item sebelum potongan. */
    public int getSubtotal() {
        int total = 0;
        for (ItemKeranjang i : item) {
            total += i.getSubtotal();
        }
        return total;
    }

    /** Jumlah yang dibayar pelanggan (setelah potongan promo). */
    public int getTotal() {
        return Math.max(0, getSubtotal() - diskon);
    }
}
