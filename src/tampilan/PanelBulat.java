package tampilan;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Panel bersudut membulat dengan bayangan lembut opsional. */
public class PanelBulat extends JPanel {

    private Color warna;
    private Color garis;
    private final int radius;
    private final int bayangan;

    public PanelBulat(Color warna, int radius, int bayangan) {
        this.warna = warna;
        this.radius = radius;
        this.bayangan = bayangan;
        setOpaque(false);
    }

    public PanelBulat(Color warna, int radius) {
        this(warna, radius, 0);
    }

    public void setWarna(Color warna) {
        this.warna = warna;
        repaint();
    }

    public void setGaris(Color garis) {
        this.garis = garis;
        repaint();
    }

    /** Ruang dalam; ukuran bayangan sudah ditambahkan otomatis. */
    public void setIsi(int atas, int kiri, int bawah, int kanan) {
        int s = bayangan;
        setBorder(BorderFactory.createEmptyBorder(atas + s, kiri + s, bawah + s, kanan + s));
    }

    public void setIsi(int semua) {
        setIsi(semua, semua, semua, semua);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int s = bayangan;
        for (int i = 0; i < s; i++) {
            g2.setColor(new Color(20, 60, 30, 9));
            g2.fillRoundRect(i, i + 1, w - 2 * i, h - 2 * i - 1, radius + s - i, radius + s - i);
        }
        g2.setColor(warna);
        g2.fillRoundRect(s, s, w - 2 * s, h - 2 * s - 1, radius, radius);
        if (garis != null) {
            g2.setColor(garis);
            g2.drawRoundRect(s, s, w - 2 * s - 1, h - 2 * s - 2, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
