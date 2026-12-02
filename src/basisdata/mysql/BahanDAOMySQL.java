package basisdata.mysql;

import basisdata.BahanDAO;
import basisdata.GalatData;
import basisdata.KoneksiDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.BahanBaku;

public class BahanDAOMySQL implements BahanDAO {

    @Override
    public List<BahanBaku> semua() {
        String sql = "SELECT kode, nama, satuan, stok, stok_minimum FROM bahan_baku ORDER BY kode";
        List<BahanBaku> hasil = new ArrayList<BahanBaku>();
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new BahanBaku(rs.getString("kode"), rs.getString("nama"), rs.getString("satuan"),
                        rs.getBigDecimal("stok"), rs.getBigDecimal("stok_minimum")));
            }
            return hasil;
        } catch (SQLException e) {
            throw new GalatData("Gagal memuat stok bahan", e);
        }
    }

    @Override
    public void catatMasuk(String kode, BigDecimal jumlah, int hargaTotal, int idPengguna) {
        Connection c = null;
        try {
            c = KoneksiDB.getInstance().getKoneksi();
            c.setAutoCommit(false);

            try (PreparedStatement ps = c.prepareStatement("UPDATE bahan_baku SET stok = stok + ? WHERE kode = ?")) {
                ps.setBigDecimal(1, jumlah);
                ps.setString(2, kode);
                if (ps.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Bahan " + kode + " tidak ditemukan");
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO mutasi_stok (kode_bahan, jenis, jumlah, keterangan, id_pengguna) "
                    + "VALUES (?, 'MASUK', ?, 'Pembelian bahan', ?)")) {
                ps.setString(1, kode);
                ps.setBigDecimal(2, jumlah);
                ps.setInt(3, idPengguna);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO pembelian_bahan (kode_bahan, jumlah, harga_total, tanggal, id_pengguna) "
                    + "VALUES (?, ?, ?, CURDATE(), ?)")) {
                ps.setString(1, kode);
                ps.setBigDecimal(2, jumlah);
                ps.setInt(3, hargaTotal);
                ps.setInt(4, idPengguna);
                ps.executeUpdate();
            }
            c.commit();
        } catch (SQLException e) {
            Jdbc.batalkan(c);
            throw new GalatData("Gagal mencatat bahan masuk", e);
        } catch (RuntimeException e) {
            Jdbc.batalkan(c);
            throw e;
        } finally {
            Jdbc.tutup(c);
        }
    }

    @Override
    public void catatKeluar(String kode, BigDecimal jumlah, int idPengguna) {
        Connection c = null;
        try {
            c = KoneksiDB.getInstance().getKoneksi();
            c.setAutoCommit(false);

            // Syarat stok >= jumlah ada di dalam UPDATE, jadi stok tidak pernah negatif.
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE bahan_baku SET stok = stok - ? WHERE kode = ? AND stok >= ?")) {
                ps.setBigDecimal(1, jumlah);
                ps.setString(2, kode);
                ps.setBigDecimal(3, jumlah);
                if (ps.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Stok tidak cukup untuk pemakaian sebanyak " + jumlah.stripTrailingZeros().toPlainString());
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO mutasi_stok (kode_bahan, jenis, jumlah, keterangan, id_pengguna) "
                    + "VALUES (?, 'KELUAR', ?, 'Pemakaian bahan', ?)")) {
                ps.setString(1, kode);
                ps.setBigDecimal(2, jumlah);
                ps.setInt(3, idPengguna);
                ps.executeUpdate();
            }
            c.commit();
        } catch (SQLException e) {
            Jdbc.batalkan(c);
            throw new GalatData("Gagal mencatat pemakaian bahan", e);
        } catch (RuntimeException e) {
            Jdbc.batalkan(c);
            throw e;
        } finally {
            Jdbc.tutup(c);
        }
    }
}
