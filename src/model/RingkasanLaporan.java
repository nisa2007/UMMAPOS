package model;

public class RingkasanLaporan {

    private final long totalPenjualan;
    private final int jumlahTransaksi;
    private final int promoDiklaim;
    private final long totalDiskon;

    public RingkasanLaporan(long totalPenjualan, int jumlahTransaksi, int promoDiklaim, long totalDiskon) {
        this.totalPenjualan = totalPenjualan;
        this.jumlahTransaksi = jumlahTransaksi;
        this.promoDiklaim = promoDiklaim;
        this.totalDiskon = totalDiskon;
    }

    public RingkasanLaporan(long totalPenjualan, int jumlahTransaksi, int promoDiklaim) {
        this(totalPenjualan, jumlahTransaksi, promoDiklaim, 0);
    }

    /** Pendapatan bersih (sudah dipotong promo harian). */
    public long getTotalPenjualan() { return totalPenjualan; }
    public int getJumlahTransaksi() { return jumlahTransaksi; }
    public int getPromoDiklaim() { return promoDiklaim; }
    /** Total rupiah potongan promo harian pada periode ini. */
    public long getTotalDiskon() { return totalDiskon; }
}
