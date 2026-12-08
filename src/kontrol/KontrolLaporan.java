package kontrol;

import basisdata.LaporanDAO;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import model.MetodeBayar;
import model.ProdukTerlaris;
import model.RingkasanLaporan;
import util.Format;

public class KontrolLaporan {

    private final LaporanDAO laporanDAO;

    public KontrolLaporan(LaporanDAO laporanDAO) {
        this.laporanDAO = laporanDAO;
    }

    private static void periksa(LocalDate dari, LocalDate sampai) {
        if (dari.isAfter(sampai)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir");
        }
    }

    public RingkasanLaporan ringkasan(LocalDate dari, LocalDate sampai) {
        periksa(dari, sampai);
        return laporanDAO.ringkasan(dari, sampai);
    }

    public List<ProdukTerlaris> terlaris(LocalDate dari, LocalDate sampai) {
        periksa(dari, sampai);
        return laporanDAO.terlaris(dari, sampai, 5);
    }

    /** Teks laporan untuk dicetak. */
    public String teksLaporan(LocalDate dari, LocalDate sampai) {
        RingkasanLaporan r = ringkasan(dari, sampai);
        StringBuilder sb = new StringBuilder();
        sb.append("LAPORAN PENJUALAN - CEMILAN UMMA FAQIH\n");
        sb.append("Periode: ").append(Format.tanggal(dari)).append(" s/d ").append(Format.tanggal(sampai)).append("\n\n");
        sb.append("Total penjualan   : ").append(Format.rupiah(r.getTotalPenjualan())).append("\n");
        sb.append("Potongan promo    : ").append(Format.rupiah(r.getTotalDiskon())).append("\n");
        sb.append("Jumlah transaksi  : ").append(r.getJumlahTransaksi()).append("\n");
        for (MetodeBayar m : MetodeBayar.values()) {
            sb.append(String.format("%-18s: ", "Via " + m.getLabel())).append(Format.rupiah(r.totalMetode(m))).append("\n");
        }
        sb.append("Promo diklaim     : ").append(r.getPromoDiklaim()).append("\n\n");
        sb.append("Produk terlaris:\n");
        int no = 1;
        for (ProdukTerlaris p : terlaris(dari, sampai)) {
            sb.append(no++).append(". ").append(p.getNama()).append(" - ").append(p.getJumlah()).append(" porsi\n");
        }
        return sb.toString();
    }

    /** CSV berpemisah titik koma dan berawalan BOM agar rapi saat dibuka di Excel versi Indonesia. */
    public void eksporCsv(File berkas, LocalDate dari, LocalDate sampai) {
        RingkasanLaporan r = ringkasan(dari, sampai);
        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("Laporan Penjualan;").append(Format.tanggal(dari)).append(" - ").append(Format.tanggal(sampai)).append("\n");
        sb.append("Total Penjualan;").append(r.getTotalPenjualan()).append("\n");
        sb.append("Potongan Promo;").append(r.getTotalDiskon()).append("\n");
        sb.append("Jumlah Transaksi;").append(r.getJumlahTransaksi()).append("\n");
        for (MetodeBayar m : MetodeBayar.values()) {
            sb.append("Via ").append(m.getLabel()).append(';').append(r.totalMetode(m)).append("\n");
        }
        sb.append("Promo Diklaim;").append(r.getPromoDiklaim()).append("\n\n");
        sb.append("Produk Terlaris;Jumlah Terjual\n");
        for (ProdukTerlaris p : terlaris(dari, sampai)) {
            sb.append(p.getNama()).append(';').append(p.getJumlah()).append("\n");
        }
        try {
            Files.write(berkas.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menulis berkas: " + e.getMessage());
        }
    }
}
