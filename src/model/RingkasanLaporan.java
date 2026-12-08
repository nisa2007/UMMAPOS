package model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class RingkasanLaporan {

    private final long totalPenjualan;
    private final int jumlahTransaksi;
    private final int promoDiklaim;
    private final long totalDiskon;
    private final Map<MetodeBayar, Long> perMetode;

    public RingkasanLaporan(long totalPenjualan, int jumlahTransaksi, int promoDiklaim, long totalDiskon,
            Map<MetodeBayar, Long> perMetode) {
        this.totalPenjualan = totalPenjualan;
        this.jumlahTransaksi = jumlahTransaksi;
        this.promoDiklaim = promoDiklaim;
        this.totalDiskon = totalDiskon;
        this.perMetode = perMetode == null ? new EnumMap<MetodeBayar, Long>(MetodeBayar.class)
                : new EnumMap<MetodeBayar, Long>(perMetode.isEmpty()
                        ? new EnumMap<MetodeBayar, Long>(MetodeBayar.class) : perMetode);
    }

    public RingkasanLaporan(long totalPenjualan, int jumlahTransaksi, int promoDiklaim, long totalDiskon) {
        this(totalPenjualan, jumlahTransaksi, promoDiklaim, totalDiskon, null);
    }

    public RingkasanLaporan(long totalPenjualan, int jumlahTransaksi, int promoDiklaim) {
        this(totalPenjualan, jumlahTransaksi, promoDiklaim, 0, null);
    }

    /** Pendapatan bersih (sudah dipotong promo harian). */
    public long getTotalPenjualan() { return totalPenjualan; }
    public int getJumlahTransaksi() { return jumlahTransaksi; }
    public int getPromoDiklaim() { return promoDiklaim; }
    /** Total rupiah potongan promo harian pada periode ini. */
    public long getTotalDiskon() { return totalDiskon; }

    public Map<MetodeBayar, Long> getPerMetode() {
        return Collections.unmodifiableMap(perMetode);
    }

    /** Pendapatan yang diterima lewat satu metode bayar (0 bila tidak ada). */
    public long totalMetode(MetodeBayar m) {
        Long n = perMetode.get(m);
        return n == null ? 0 : n;
    }
}
