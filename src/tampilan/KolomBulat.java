package tampilan;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JTextField;

/** Kolom teks bersudut membulat dengan teks petunjuk (placeholder). */
public class KolomBulat extends JTextField {

    private String petunjuk;

    public KolomBulat(String petunjuk) {
        this.petunjuk = petunjuk;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        setFont(Tema.font(Font.PLAIN, 13));
        setForeground(Tema.TEKS);
        setCaretColor(Tema.TEKS);
    }

    public void setPetunjuk(String petunjuk) {
        this.petunjuk = petunjuk;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? Color.WHITE : Tema.LATAR);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(hasFocus() ? Tema.HIJAU : Tema.GARIS_TEBAL);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.dispose();

        super.paintComponent(g);

        if (petunjuk != null && getText().isEmpty()) {
            Graphics2D h = (Graphics2D) g.create();
            h.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            h.setFont(getFont());
            h.setColor(new Color(0x9CA3AF));
            FontMetrics fm = h.getFontMetrics();
            Insets in = getInsets();
            h.drawString(petunjuk, in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            h.dispose();
        }
    }
}
