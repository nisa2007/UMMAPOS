package tampilan;

import basisdata.GalatData;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Warna, font, dan gaya bersama. Seluruh tampilan mengacu ke sini. */
public final class Tema {

    public static final Color HIJAU = new Color(0x1B9A44);
    public static final Color HIJAU_GELAP = new Color(0x147A35);
    public static final Color HIJAU_MUDA = new Color(0xDDEFE2);
    public static final Color LATAR = new Color(0xEEF3EF);
    public static final Color KARTU = Color.WHITE;
    public static final Color TEKS = new Color(0x1F2937);
    public static final Color TEKS_REDUP = new Color(0x6B7280);
    public static final Color GARIS = new Color(0xE2E8E4);
    public static final Color GARIS_TEBAL = new Color(0xCBD5CF);
    public static final Color BAHAYA = new Color(0xD64545);
    public static final Color BAHAYA_MUDA = new Color(0xFBE4E4);
    public static final Color LATAR_BARIS = new Color(0xF6F9F7);

    private Tema() {
    }

    public static Font font(int gaya, float ukuran) {
        return new Font("Segoe UI", gaya, 13).deriveFont(gaya, ukuran);
    }

    /** Dipanggil sekali di awal. Memakai FlatLaf bila jar-nya ada, selain itu tampilan bawaan. */
    public static void pasang() {
        try {
            Class<?> k = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            k.getMethod("setup").invoke(null);
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                // pakai bawaan Java
            }
        }
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
        UIManager.put("OptionPane.cancelButtonText", "Batal");
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("Label.font", font(Font.PLAIN, 13));
        UIManager.put("ComboBox.font", font(Font.PLAIN, 13));
        UIManager.put("Table.font", font(Font.PLAIN, 13));
        UIManager.put("TextArea.font", font(Font.PLAIN, 13));
    }

    // ---------- label ----------
    public static JLabel judul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.BOLD, 22));
        l.setForeground(TEKS);
        return l;
    }

    public static JLabel subjudul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.PLAIN, 13));
        l.setForeground(TEKS_REDUP);
        return l;
    }

    public static JLabel label(String teks, int gaya, float ukuran, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font(gaya, ukuran));
        l.setForeground(warna);
        return l;
    }

    // ---------- tabel ----------
    /** @param kolomKanan indeks kolom yang rata kanan (angka). */
    public static void gayaTabel(JTable tabel, final int... kolomKanan) {
        tabel.setRowHeight(38);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setFont(font(Font.PLAIN, 13));
        tabel.setForeground(TEKS);
        tabel.setSelectionBackground(HIJAU_MUDA);
        tabel.setSelectionForeground(TEKS);
        tabel.setFillsViewportHeight(true);
        tabel.setFocusable(false);

        final DefaultTableCellRenderer sel = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                l.setHorizontalAlignment(kanan(t.convertColumnIndexToModel(c)) ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return l;
            }

            private boolean kanan(int kolom) {
                for (int k : kolomKanan) {
                    if (k == kolom) {
                        return true;
                    }
                }
                return false;
            }
        };
        tabel.setDefaultRenderer(Object.class, sel);

        JTableHeader h = tabel.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(10, 36));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
                l.setOpaque(true);
                l.setBackground(LATAR_BARIS);
                l.setForeground(TEKS_REDUP);
                l.setFont(font(Font.BOLD, 12));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                boolean kanan = false;
                for (int k : kolomKanan) {
                    kanan |= k == t.convertColumnIndexToModel(c);
                }
                l.setHorizontalAlignment(kanan ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return l;
            }
        });
    }

    // ---------- formulir kecil untuk dialog ----------
    public static JPanel formulir(String[] label, JComponent[] isian) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 0, 4, 12);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < label.length; i++) {
            g.gridy = i;
            g.gridx = 0;
            g.weightx = 0;
            g.fill = GridBagConstraints.NONE;
            p.add(new JLabel(label[i]), g);
            g.gridx = 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            if (!isian[i].isPreferredSizeSet()) {
                isian[i].setPreferredSize(new Dimension(260, 36));
            }
            p.add(isian[i], g);
        }
        return p;
    }

    // ---------- galat ----------
    public static void galat(Component induk, Throwable ex) {
        boolean masukan = ex instanceof IllegalArgumentException || ex instanceof IllegalStateException;
        String pesan = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        if (ex instanceof GalatData) {
            String m = pesan.toLowerCase();
            if (m.contains("unknown column") || m.contains("doesn't exist")) {
                // petunjuk disesuaikan dengan kolom/tabel yang hilang
                if (m.contains("metode_bayar") || m.contains("uang_diterima")) {
                    pesan = pesan + "\n\nJalankan sql/migrasi_metode_bayar.sql di database ummapos\n"
                            + "(periksa dengan DESCRIBE transaksi;).";
                    JOptionPane.showMessageDialog(induk, pesan, "UMMAPOS", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                boolean promoHarian = m.contains("promo_harian") || m.contains("target_") || m.contains("diskon")
                        || m.contains("nama_promo") || m.contains("'hari'") || m.contains("min_belanja");
                pesan = pesan + "\n\n" + (promoHarian
                        ? "Struktur tabel promo harian belum lengkap. Jalankan sql/migrasi_promo_harian.sql\n"
                        + "(atau periksa dengan DESCRIBE promo_harian; DESCRIBE transaksi;)."
                        : "Struktur database belum diperbarui. Jalankan sql/migrasi_menu_stok_gambar.sql\n"
                        + "di database ummapos (periksa dengan DESCRIBE produk;).");
            } else {
                pesan = pesan + "\n\nPeriksa bahwa MySQL menyala dan database ummapos tersedia.";
            }
        }
        JOptionPane.showMessageDialog(induk, pesan, "UMMAPOS",
                masukan ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    // ---------- warna kategori produk: {latar, teks} ----------
    public static Color[] warnaKategori(String kategori) {
        if ("Dimsum".equalsIgnoreCase(kategori)) {
            return new Color[] {HIJAU_MUDA, HIJAU_GELAP};
        }
        if ("Kebab".equalsIgnoreCase(kategori)) {
            return new Color[] {new Color(0xFFEBD2), new Color(0xB45309)};
        }
        return new Color[] {new Color(0xE5E7EB), new Color(0x374151)};
    }
}
