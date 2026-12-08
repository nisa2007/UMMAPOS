package basisdata.mysql;

import basisdata.GalatData;
import basisdata.KoneksiDB;
import basisdata.LaporanDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.MetodeBayar;
import model.ProdukTerlaris;
import model.RingkasanLaporan;

public class LaporanDAOMySQL implements LaporanDAO {

    private static Timestamp awal(LocalDate d) {
        return Timestamp.valueOf(d.atStartOfDay());
    }

    /** Batas atas eksklusif: awal hari setelah tanggal "sampai". */
    private static Timestamp akhir(LocalDate d) {
        return Timestamp.valueOf(d.plusDays(1).atStartOfDay());
    }

    @Override
    public RingkasanLaporan ringkasan(LocalDate dari, LocalDate sampai) {
        try (Connection c = KoneksiDB.getInstance().getKoneksi()) {
            long total;
            long diskon;
            int jumlah;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COALESCE(SUM(total), 0), COUNT(*), COALESCE(SUM(diskon), 0) FROM transaksi WHERE waktu >= ? AND waktu < ?")) {
                ps.setTimestamp(1, awal(dari));
                ps.setTimestamp(2, akhir(sampai));
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getLong(1);
                    jumlah = rs.getInt(2);
                    diskon = rs.getLong(3);
                }
            }
            int klaim;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM klaim_promo WHERE waktu_klaim >= ? AND waktu_klaim < ?")) {
                ps.setTimestamp(1, awal(dari));
                ps.setTimestamp(2, akhir(sampai));
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    klaim = rs.getInt(1);
                }
            }
            Map<MetodeBayar, Long> perMetode = new EnumMap<MetodeBayar, Long>(MetodeBayar.class);
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT metode_bayar, COALESCE(SUM(total), 0) FROM transaksi "
                    + "WHERE waktu >= ? AND waktu < ? GROUP BY metode_bayar")) {
                ps.setTimestamp(1, awal(dari));
                ps.setTimestamp(2, akhir(sampai));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        MetodeBayar m = MetodeBayar.dari(rs.getString(1));
                        Long lama = perMetode.get(m);
                        perMetode.put(m, (lama == null ? 0 : lama) + rs.getLong(2));
                    }
                }
            }
            return new RingkasanLaporan(total, jumlah, klaim, diskon, perMetode);
        } catch (SQLException e) {
            throw new GalatData("Gagal memuat ringkasan laporan", e);
        }
    }

    @Override
    public List<ProdukTerlaris> terlaris(LocalDate dari, LocalDate sampai, int batas) {
        String sql = "SELECT p.nama, SUM(d.jumlah) AS terjual "
                + "FROM detail_transaksi d "
                + "JOIN transaksi t ON t.id = d.id_transaksi "
                + "JOIN produk p ON p.kode = d.kode_produk "
                + "WHERE t.waktu >= ? AND t.waktu < ? "
                + "GROUP BY p.kode, p.nama ORDER BY terjual DESC LIMIT ?";
        List<ProdukTerlaris> hasil = new ArrayList<ProdukTerlaris>();
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, awal(dari));
            ps.setTimestamp(2, akhir(sampai));
            ps.setInt(3, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new ProdukTerlaris(rs.getString("nama"), rs.getInt("terjual")));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new GalatData("Gagal memuat produk terlaris", e);
        }
    }
}
