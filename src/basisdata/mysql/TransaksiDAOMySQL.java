package basisdata.mysql;

import basisdata.GalatData;
import basisdata.KoneksiDB;
import basisdata.TransaksiDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import model.ItemKeranjang;
import model.Transaksi;

public class TransaksiDAOMySQL implements TransaksiDAO {

    @Override
    public int simpan(Transaksi t) {
        Connection c = null;
        try {
            c = KoneksiDB.getInstance().getKoneksi();
            c.setAutoCommit(false);

            int idTransaksi = 0;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO transaksi (id_pelanggan, id_pengguna, waktu, total, diskon, nama_promo, metode_bayar, uang_diterima) "
                    + "VALUES (?,?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                if (t.getIdPelanggan() == null) {
                    ps.setNull(1, Types.INTEGER);
                } else {
                    ps.setInt(1, t.getIdPelanggan());
                }
                ps.setInt(2, t.getIdPengguna());
                ps.setTimestamp(3, Timestamp.valueOf(t.getWaktu()));
                ps.setInt(4, t.getTotal()); // jumlah yang dibayar, setelah potongan promo
                ps.setInt(5, t.getDiskon());
                if (t.getNamaPromo() == null) {
                    ps.setNull(6, Types.VARCHAR);
                } else {
                    ps.setString(6, t.getNamaPromo());
                }
                ps.setString(7, t.getMetode().name());
                if (t.getUangDiterima() == null) {
                    ps.setNull(8, Types.INTEGER);
                } else {
                    ps.setInt(8, t.getUangDiterima());
                }
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    idTransaksi = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO detail_transaksi (id_transaksi, kode_produk, jumlah, harga_satuan) VALUES (?,?,?,?)")) {
                for (ItemKeranjang it : t.getItem()) {
                    ps.setInt(1, idTransaksi);
                    ps.setString(2, it.getProduk().getKode());
                    ps.setInt(3, it.getJumlah());
                    ps.setInt(4, it.getProduk().getHarga());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // Kurangi stok menu. Syarat stok >= jumlah ada di dalam UPDATE, jadi stok tidak pernah negatif
            // dan dua kasir yang menjual porsi terakhir bersamaan tidak bisa lolos keduanya.
            // Diurutkan per kode agar urutan penguncian baris selalu sama (mencegah deadlock).
            List<ItemKeranjang> urut = new ArrayList<ItemKeranjang>(t.getItem());
            Collections.sort(urut, new Comparator<ItemKeranjang>() {
                public int compare(ItemKeranjang a, ItemKeranjang b) {
                    return a.getProduk().getKode().compareTo(b.getProduk().getKode());
                }
            });
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE produk SET stok = stok - ? WHERE kode = ? AND stok >= ?")) {
                for (ItemKeranjang it : urut) {
                    ps.setInt(1, it.getJumlah());
                    ps.setString(2, it.getProduk().getKode());
                    ps.setInt(3, it.getJumlah());
                    if (ps.executeUpdate() != 1) {
                        throw new IllegalArgumentException("Stok " + it.getProduk().getNama()
                                + " tidak cukup untuk " + it.getJumlah() + " porsi. Daftar menu sudah dimuat ulang.");
                    }
                }
            }

            // Satu transaksi dengan pelanggan = satu struk (kolom id_transaksi UNIQUE).
            if (t.getIdPelanggan() != null) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO struk (id_transaksi, id_pelanggan) VALUES (?,?)")) {
                    ps.setInt(1, idTransaksi);
                    ps.setInt(2, t.getIdPelanggan());
                    ps.executeUpdate();
                }
            }

            c.commit();
            return idTransaksi;
        } catch (SQLException e) {
            Jdbc.batalkan(c);
            throw new GalatData("Gagal menyimpan transaksi", e);
        } catch (RuntimeException e) {
            Jdbc.batalkan(c);
            throw e;
        } finally {
            Jdbc.tutup(c);
        }
    }
}
