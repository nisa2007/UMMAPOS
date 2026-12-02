package model;

import java.math.BigDecimal;

public class BahanBaku {

    private final String kode;
    private final String nama;
    private final String satuan;
    private final BigDecimal stok;
    private final BigDecimal stokMinimum;

    public BahanBaku(String kode, String nama, String satuan, BigDecimal stok, BigDecimal stokMinimum) {
        this.kode = kode;
        this.nama = nama;
        this.satuan = satuan;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getSatuan() { return satuan; }
    public BigDecimal getStok() { return stok; }
    public BigDecimal getStokMinimum() { return stokMinimum; }

    /** Menipis bila stok KURANG DARI minimum (stok sama dengan minimum masih Aman, sesuai wireframe). */
    public boolean isMenipis() {
        return stok.compareTo(stokMinimum) < 0;
    }

    @Override
    public String toString() {
        return nama + " (" + satuan + ")";
    }
}
