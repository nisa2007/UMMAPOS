package basisdata.mysql;

import basisdata.GalatData;
import basisdata.KategoriDAO;
import basisdata.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Kategori;

public class KategoriDAOMySQL implements KategoriDAO {

    private static final String SEMUA = "SELECT x.nama, k.ikon, k.gambar, "
            + "(SELECT COUNT(*) FROM produk p WHERE p.kategori = x.nama) AS jumlah "
            + "FROM (SELECT nama FROM kategori UNION SELECT DISTINCT kategori AS nama FROM produk) x "
            + "LEFT JOIN kategori k ON k.nama = x.nama ORDER BY x.nama";

    @Override
    public List<Kategori> semua() {
        List<Kategori> hasil = new ArrayList<Kategori>();
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(SEMUA);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Kategori(rs.getString("nama"), rs.getString("ikon"),
                        rs.getBytes("gambar"), rs.getInt("jumlah")));
            }
            return hasil;
        } catch (SQLException e) {
            throw new GalatData("Gagal memuat kategori", e);
        }
    }

    private static boolean ada(Connection c, String nama) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM (SELECT nama FROM kategori UNION SELECT DISTINCT kategori FROM produk) x WHERE x.nama = ?")) {
            ps.setString(1, nama);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void simpanBaris(Connection c, String nama, String ikon, byte[] gambar) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO kategori (nama, ikon, gambar) VALUES (?,?,?)")) {
            ps.setString(1, nama);
            if (ikon == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, ikon);
            }
            if (gambar == null) {
                ps.setNull(3, Types.BLOB);
            } else {
                ps.setBytes(3, gambar);
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void tambah(String nama, String ikon, byte[] gambar) {
        try (Connection c = KoneksiDB.getInstance().getKoneksi()) {
            if (ada(c, nama)) {
                throw new IllegalArgumentException("Kategori \"" + nama + "\" sudah ada");
            }
            simpanBaris(c, nama, ikon, gambar);
        } catch (SQLException e) {
            throw new GalatData("Gagal menambah kategori", e);
        }
    }

    @Override
    public void ubah(String namaLama, String namaBaru, String ikon, byte[] gambar) {
        Connection c = null;
        try {
            c = KoneksiDB.getInstance().getKoneksi();
            c.setAutoCommit(false);

            if (!namaBaru.equalsIgnoreCase(namaLama) && ada(c, namaBaru)) {
                throw new IllegalArgumentException("Kategori \"" + namaBaru + "\" sudah ada");
            }
            if (!namaBaru.equals(namaLama)) {
                try (PreparedStatement ps = c.prepareStatement("UPDATE produk SET kategori = ? WHERE kategori = ?")) {
                    ps.setString(1, namaBaru);
                    ps.setString(2, namaLama);
                    ps.executeUpdate();
                }
                // promo harian yang menargetkan kategori ini ikut berganti nama
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE promo_harian SET target_nilai = ? WHERE target_jenis = 'KATEGORI' AND target_nilai = ?")) {
                    ps.setString(1, namaBaru);
                    ps.setString(2, namaLama);
                    ps.executeUpdate();
                }
            }
            // hapus lalu isi ulang: sekaligus menangani kategori lama yang baru ada di tabel produk
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM kategori WHERE nama = ?")) {
                ps.setString(1, namaLama);
                ps.executeUpdate();
            }
            simpanBaris(c, namaBaru, ikon, gambar);
            c.commit();
        } catch (SQLException e) {
            Jdbc.batalkan(c);
            throw new GalatData("Gagal mengubah kategori", e);
        } catch (RuntimeException e) {
            Jdbc.batalkan(c);
            throw e;
        } finally {
            Jdbc.tutup(c);
        }
    }

    @Override
    public void hapus(String nama) {
        try (Connection c = KoneksiDB.getInstance().getKoneksi()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM produk WHERE kategori = ?")) {
                ps.setString(1, nama);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        throw new IllegalArgumentException("Masih ada " + rs.getInt(1) + " menu di kategori \"" + nama
                                + "\". Pindahkan menunya ke kategori lain dulu.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM kategori WHERE nama = ?")) {
                ps.setString(1, nama);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new GalatData("Gagal menghapus kategori", e);
        }
    }
}
