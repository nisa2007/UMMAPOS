package basisdata.mysql;

import basisdata.GalatData;
import basisdata.KoneksiDB;
import basisdata.PenggunaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Pengguna;

public class PenggunaDAOMySQL implements PenggunaDAO {

    @Override
    public Pengguna cariBerdasarkanLogin(String username, String sandi) {
        String sql = "SELECT id, username, kata_sandi, nama, peran FROM pengguna WHERE username = ?";
        try (Connection c = KoneksiDB.getInstance().getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // dibandingkan di Java agar sandi peka huruf besar-kecil
                    // (kolasi MySQL unicode_ci tidak peka huruf)
                    if (rs.getString("kata_sandi").equals(sandi)
                            && rs.getString("username").equalsIgnoreCase(username)) {
                        return new Pengguna(rs.getInt("id"), rs.getString("username"),
                                rs.getString("nama"), rs.getString("peran"));
                    }
                }
                return null;
            }
        } catch (SQLException e) {
            throw new GalatData("Gagal memeriksa login", e);
        }
    }
}
