package basisdata.mysql;

import basisdata.GalatData;
import basisdata.KoneksiDB;
import basisdata.PromoHarianDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.PromoHarian;

public class PromoHarianDAOMySQL implements PromoHarianDAO {

    @Override
    public List<PromoHarian> semua() {
        String sql = "SELECT id, nama, jenis, nilai, min_belanja, target_jenis, target_nilai, hari, aktif "
                + "FROM promo_harian ORDER BY nama";
        List<PromoHarian> hasil = new ArrayList<PromoHarian>();
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new PromoHarian(rs.getInt("id"), rs.getString("nama"),
                        PromoHarian.Jenis.valueOf(rs.getString("jenis")), rs.getInt("nilai"),
                        rs.getInt("min_belanja"), PromoHarian.Target.valueOf(rs.getString("target_jenis")),
                        rs.getString("target_nilai"), PromoHarian.hariDariAngka(rs.getString("hari")),
                        rs.getInt("aktif") == 1));
            }
            return hasil;
        } catch (SQLException e) {
            throw new GalatData("Gagal memuat promo harian", e);
        }
    }

    @Override
    public void tambah(PromoHarian p) {
        String sql = "INSERT INTO promo_harian (nama, jenis, nilai, min_belanja, target_jenis, target_nilai, hari, aktif) "
                + "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(8, p.isAktif() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GalatData("Gagal menambah promo", e);
        }
    }

    @Override
    public void ubah(PromoHarian p) {
        String sql = "UPDATE promo_harian SET nama = ?, jenis = ?, nilai = ?, min_belanja = ?, target_jenis = ?, "
                + "target_nilai = ?, hari = ? WHERE id = ?";
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(8, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GalatData("Gagal mengubah promo", e);
        }
    }

    private static void isi(PreparedStatement ps, PromoHarian p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getJenis().name());
        ps.setInt(3, p.getNilai());
        ps.setInt(4, p.getMinBelanja());
        ps.setString(5, p.getTarget().name());
        if (p.getTargetNilai() == null) {
            ps.setNull(6, Types.VARCHAR);
        } else {
            ps.setString(6, p.getTargetNilai());
        }
        ps.setString(7, p.hariAngka());
    }

    @Override
    public void setAktif(int id, boolean aktif) {
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement("UPDATE promo_harian SET aktif = ? WHERE id = ?")) {
            ps.setInt(1, aktif ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GalatData("Gagal mengubah status promo", e);
        }
    }

    @Override
    public void hapus(int id) {
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement("DELETE FROM promo_harian WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GalatData("Gagal menghapus promo", e);
        }
    }
}
