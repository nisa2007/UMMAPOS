package basisdata.mysql;

import basisdata.GalatData;
import basisdata.KoneksiDB;
import basisdata.PromoDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.KlaimPromo;

public class PromoDAOMySQL implements PromoDAO {

    @Override
    public int hitungStrukBelumKlaim(int idPelanggan) {
        String sql = "SELECT COUNT(*) FROM struk WHERE id_pelanggan = ? AND id_klaim IS NULL";
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new GalatData("Gagal menghitung struk", e);
        }
    }

    @Override
    public boolean klaim(int idPelanggan, int idPengguna, int syarat, String hadiah) {
        Connection c = null;
        try {
            c = KoneksiDB.getInstance().getKoneksi();
            c.setAutoCommit(false);

            // 1. Kunci baris pelanggan: dua klik klaim bersamaan tidak bisa lolos keduanya.
            try (PreparedStatement ps = c.prepareStatement("SELECT id FROM pelanggan WHERE id = ? FOR UPDATE")) {
                ps.setInt(1, idPelanggan);
                ps.executeQuery().close();
            }

            // 2. Hitung struk yang belum diklaim.
            int jumlah;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM struk WHERE id_pelanggan = ? AND id_klaim IS NULL")) {
                ps.setInt(1, idPelanggan);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    jumlah = rs.getInt(1);
                }
            }
            if (jumlah < syarat) {
                c.rollback();
                return false;
            }

            // 3. Catat klaim.
            int idKlaim;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO klaim_promo (id_pelanggan, id_pengguna, hadiah) VALUES (?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idPelanggan);
                ps.setInt(2, idPengguna);
                ps.setString(3, hadiah);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    idKlaim = rs.getInt(1);
                }
            }

            // 4. Tandai struk tertua sebanyak syarat sebagai sudah diklaim.
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE struk SET id_klaim = ? WHERE id_pelanggan = ? AND id_klaim IS NULL "
                    + "ORDER BY id LIMIT ?")) {
                ps.setInt(1, idKlaim);
                ps.setInt(2, idPelanggan);
                ps.setInt(3, syarat);
                ps.executeUpdate();
            }

            c.commit();
            return true;
        } catch (SQLException e) {
            Jdbc.batalkan(c);
            throw new GalatData("Gagal mencatat klaim promo", e);
        } catch (RuntimeException e) {
            Jdbc.batalkan(c);
            throw e;
        } finally {
            Jdbc.tutup(c);
        }
    }

    @Override
    public List<KlaimPromo> riwayat(int idPelanggan) {
        String sql = "SELECT id, waktu_klaim, hadiah FROM klaim_promo WHERE id_pelanggan = ? ORDER BY id DESC";
        List<KlaimPromo> hasil = new ArrayList<KlaimPromo>();
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new KlaimPromo(rs.getInt("id"),
                            rs.getTimestamp("waktu_klaim").toLocalDateTime(), rs.getString("hadiah")));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new GalatData("Gagal memuat riwayat klaim", e);
        }
    }
}
