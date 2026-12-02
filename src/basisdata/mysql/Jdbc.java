package basisdata.mysql;

import java.sql.Connection;
import java.sql.SQLException;

/** Pembantu kecil untuk transaksi JDBC. */
final class Jdbc {

    private Jdbc() {
    }

    static void batalkan(Connection c) {
        if (c != null) {
            try {
                c.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    static void tutup(Connection c) {
        if (c != null) {
            try {
                c.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            try {
                c.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
