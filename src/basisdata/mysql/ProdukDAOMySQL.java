package basisdata.mysql;

import basisdata.GalatData;
import basisdata.KoneksiDB;
import basisdata.ProdukDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Produk;

public class ProdukDAOMySQL implements ProdukDAO {

    private static final String KOLOM = "kode, nama, kategori, harga, aktif, stok, gambar";

    private List<Produk> baca(String sql) {
        List<Produk> hasil = new ArrayList<Produk>();
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Produk(rs.getString("kode"), rs.getString("nama"), rs.getString("kategori"),
                        rs.getInt("harga"), rs.getInt("aktif") == 1, rs.getInt("stok"), rs.getBytes("gambar")));
            }
            return hasil;
        } catch (SQLException e) {
            throw new GalatData("Gagal memuat daftar menu", e);
        }
    }

    @Override
    public List<Produk> semuaAktif() {
        return baca("SELECT " + KOLOM + " FROM produk WHERE aktif = 1 ORDER BY kategori, kode");
    }

    @Override
    public List<Produk> semua() {
        return baca("SELECT " + KOLOM + " FROM produk ORDER BY kategori, kode");
    }

    @Override
    public void tambah(Produk p) {
        String sql = "INSERT INTO produk (kode, nama, kategori, harga, aktif, stok, gambar) VALUES (?,?,?,?,1,?,?)";
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getKategori());
            ps.setInt(4, p.getHarga());
            ps.setInt(5, p.getStok());
            if (p.getGambar() == null) {
                ps.setNull(6, Types.BLOB);
            } else {
                ps.setBytes(6, p.getGambar());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GalatData("Gagal menambah menu", e);
        }
    }

    @Override
    public void ubah(Produk p) {
        String sql = "UPDATE produk SET nama = ?, kategori = ?, harga = ?, stok = ? WHERE kode = ?";
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getKategori());
            ps.setInt(3, p.getHarga());
            ps.setInt(4, p.getStok());
            ps.setString(5, p.getKode());
            if (ps.executeUpdate() != 1) {
                throw new IllegalArgumentException("Menu " + p.getKode() + " tidak ditemukan");
            }
        } catch (SQLException e) {
            throw new GalatData("Gagal mengubah menu", e);
        }
    }

    @Override
    public void setAktif(String kode, boolean aktif) {
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement("UPDATE produk SET aktif = ? WHERE kode = ?")) {
            ps.setInt(1, aktif ? 1 : 0);
            ps.setString(2, kode);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GalatData("Gagal mengubah status menu", e);
        }
    }

    @Override
    public void setGambar(String kode, byte[] gambar) {
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement("UPDATE produk SET gambar = ? WHERE kode = ?")) {
            if (gambar == null) {
                ps.setNull(1, Types.BLOB);
            } else {
                ps.setBytes(1, gambar);
            }
            ps.setString(2, kode);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GalatData("Gagal menyimpan foto menu", e);
        }
    }

    @Override
    public void tambahStok(String kode, int jumlah) {
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement("UPDATE produk SET stok = stok + ? WHERE kode = ?")) {
            ps.setInt(1, jumlah);
            ps.setString(2, kode);
            if (ps.executeUpdate() != 1) {
                throw new IllegalArgumentException("Menu " + kode + " tidak ditemukan");
            }
        } catch (SQLException e) {
            throw new GalatData("Gagal menambah stok menu", e);
        }
    }
}
