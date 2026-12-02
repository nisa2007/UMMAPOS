package basisdata.mysql;

import basisdata.GalatData;
import basisdata.KoneksiDB;
import basisdata.PelangganDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Pelanggan;
import model.RingkasanPelanggan;

public class PelangganDAOMySQL implements PelangganDAO {

    @Override
    public List<Pelanggan> cari(String kata) {
        String sql = "SELECT id, nama, no_hp FROM pelanggan WHERE nama LIKE ? OR no_hp LIKE ? "
                + "ORDER BY nama LIMIT 20";
        List<Pelanggan> hasil = new ArrayList<Pelanggan>();
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pelanggan(rs.getInt("id"), rs.getString("nama"), rs.getString("no_hp")));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new GalatData("Gagal mencari pelanggan", e);
        }
    }

    @Override
    public Pelanggan cariByNoHp(String noHp) {
        String sql = "SELECT id, nama, no_hp FROM pelanggan WHERE no_hp = ?";
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noHp);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Pelanggan(rs.getInt("id"), rs.getString("nama"), rs.getString("no_hp")) : null;
            }
        } catch (SQLException e) {
            throw new GalatData("Gagal mencari pelanggan", e);
        }
    }

    @Override
    public Pelanggan tambah(String nama, String noHp) {
        if (cariByNoHp(noHp) != null) {
            throw new IllegalArgumentException("Nomor HP " + noHp + " sudah terdaftar");
        }
        String sql = "INSERT INTO pelanggan (nama, no_hp) VALUES (?, ?)";
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, noHp);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return new Pelanggan(rs.getInt(1), nama, noHp);
            }
        } catch (SQLException e) {
            throw new GalatData("Gagal menambah pelanggan", e);
        }
    }

    @Override
    public void ubah(int id, String nama, String noHp) {
        try (Connection c = KoneksiDB.getInstance().getKoneksi()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT id FROM pelanggan WHERE no_hp = ? AND id <> ?")) {
                ps.setString(1, noHp);
                ps.setInt(2, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Nomor HP " + noHp + " sudah dipakai pelanggan lain");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE pelanggan SET nama = ?, no_hp = ? WHERE id = ?")) {
                ps.setString(1, nama);
                ps.setString(2, noHp);
                ps.setInt(3, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new GalatData("Gagal mengubah pelanggan", e);
        }
    }

    @Override
    public List<RingkasanPelanggan> ringkasan(String kata) {
        String sql = "SELECT p.id, p.nama, p.no_hp, "
                + "(SELECT COUNT(*) FROM struk s WHERE s.id_pelanggan = p.id AND s.id_klaim IS NULL) AS struk_aktif, "
                + "(SELECT COUNT(*) FROM klaim_promo k WHERE k.id_pelanggan = p.id) AS jumlah_klaim "
                + "FROM pelanggan p WHERE p.nama LIKE ? OR p.no_hp LIKE ? ORDER BY p.nama";
        List<RingkasanPelanggan> hasil = new ArrayList<RingkasanPelanggan>();
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pelanggan p = new Pelanggan(rs.getInt("id"), rs.getString("nama"), rs.getString("no_hp"));
                    hasil.add(new RingkasanPelanggan(p, rs.getInt("struk_aktif"), rs.getInt("jumlah_klaim")));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new GalatData("Gagal memuat daftar pelanggan", e);
        }
    }
}
