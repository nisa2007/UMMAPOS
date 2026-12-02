package tampilan;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** Lingkaran berisi inisial, dipakai sebagai logo dan pengganti foto produk. */
public class Avatar extends JComponent {

    private final String teks;
    private final Color latar;
    private final Color huruf;

    public Avatar(String teks, int ukuran, Color latar, Color huruf) {
        this.teks = teks;
        this.latar = latar;
        this.huruf = huruf;
        setPreferredSize(new Dimension(ukuran, ukuran));
        setMinimumSize(new Dimension(ukuran, ukuran));
        setMaximumSize(new Dimension(ukuran, ukuran));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(latar);
        g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
        g2.setColor(huruf);
        g2.setFont(Tema.font(Font.BOLD, getWidth() * 0.38f));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(teks, (getWidth() - fm.stringWidth(teks)) / 2,
                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
