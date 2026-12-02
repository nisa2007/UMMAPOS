package tampilan;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;
import model.Kategori;

/** Kartu kategori: ikon di atas, nama, dan jumlah menu. Dipilih = hijau muda dengan garis hijau. */
public class KartuKategori extends JComponent {

    private String label;
    private String keterangan;
    private Kategori kategori; // null = ikon "Semua"
    private final boolean terpilih;
    private boolean sorot;

    public KartuKategori(String label, String keterangan, Kategori kategori, boolean terpilih, final Runnable klik) {
        this.label = label;
        this.keterangan = keterangan;
        this.kategori = kategori;
        this.terpilih = terpilih;
        setOpaque(false);
        Dimension d = new Dimension(100, 92);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
        if (klik != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    klik.run();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    sorot = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sorot = false;
                    repaint();
                }
            });
        }
    }

    /** Dipakai pratinjau di formulir kategori. */
    public void atur(String label, String keterangan, Kategori kategori) {
        this.label = label;
        this.keterangan = keterangan;
        this.kategori = kategori;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        g2.setColor(terpilih ? Tema.HIJAU_MUDA : sorot ? new Color(0xF4F9F5) : Color.WHITE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 20, 20);
        g2.setColor(terpilih ? Tema.HIJAU : Tema.GARIS);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);

        Color warna = terpilih ? Tema.HIJAU_GELAP : new Color(0x4B5563);
        int ik = 36;
        IkonKategori.lukisKategori(g2, kategori, (w - ik) / 2, 10, ik, warna);

        g2.setFont(Tema.font(Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        String teks = potong(label, fm, w - 14);
        g2.setColor(Tema.TEKS);
        g2.drawString(teks, (w - fm.stringWidth(teks)) / 2, 62);

        g2.setFont(Tema.font(Font.PLAIN, 11));
        fm = g2.getFontMetrics();
        String ket = potong(keterangan, fm, w - 14);
        g2.setColor(Tema.TEKS_REDUP);
        g2.drawString(ket, (w - fm.stringWidth(ket)) / 2, 78);
        g2.dispose();
    }

    private static String potong(String teks, FontMetrics fm, int lebar) {
        if (teks == null) {
            return "";
        }
        if (fm.stringWidth(teks) <= lebar) {
            return teks;
        }
        String t = teks;
        while (t.length() > 1 && fm.stringWidth(t + "...") > lebar) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "...";
    }
}
