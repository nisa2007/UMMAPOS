package tampilan;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** Deretan kotak struk: kotak terisi = struk yang sudah terkumpul (seperti wireframe 7 dari 10). */
public class PapanStruk extends JComponent {

    private int terisi;
    private int total = 10;

    public PapanStruk() {
        setPreferredSize(new Dimension(300, 40));
        setMinimumSize(new Dimension(100, 40));
    }

    public void atur(int terisi, int total) {
        this.terisi = terisi;
        this.total = Math.max(1, total);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int jarak = 8;
        int sisi = Math.min(40, (getWidth() - jarak * (total - 1)) / total);
        for (int i = 0; i < total; i++) {
            int x = i * (sisi + jarak);
            if (i < terisi) {
                g2.setColor(Tema.HIJAU);
                g2.fillRoundRect(x, 0, sisi, sisi, 10, 10);
            } else {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(x, 0, sisi, sisi, 10, 10);
                g2.setColor(Tema.GARIS_TEBAL);
                g2.drawRoundRect(x, 0, sisi, sisi, 10, 10);
            }
        }
        g2.dispose();
    }
}
