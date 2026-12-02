package tampilan;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/** Tombol bersudut membulat yang melukis dirinya sendiri (tidak bergantung Look and Feel). */
public class TombolBulat extends JButton {

    public enum Gaya { UTAMA, SEKUNDER, OUTLINE, BAHAYA, MENU }

    private final Gaya gaya;
    private boolean terpilih;
    private int radius = 16;
    private boolean rataKiri;

    public TombolBulat(String teks, Gaya gaya) {
        super(teks);
        this.gaya = gaya;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setMargin(new Insets(0, 0, 0, 0));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        setFont(Tema.font(java.awt.Font.BOLD, 13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (gaya == Gaya.MENU) {
            rataKiri = true;
            setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        }
    }

    /** Tombol persegi kecil untuk stepper (- dan +). */
    public static TombolBulat kecil(String teks) {
        TombolBulat t = new TombolBulat(teks, Gaya.OUTLINE);
        t.setBorder(BorderFactory.createEmptyBorder());
        t.radius = 10;
        t.setPreferredSize(new Dimension(28, 28));
        return t;
    }

    public void setTerpilih(boolean terpilih) {
        this.terpilih = terpilih;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        FontMetrics fm = getFontMetrics(getFont());
        Insets in = getInsets();
        return new Dimension(fm.stringWidth(getText()) + in.left + in.right, fm.getHeight() + in.top + in.bottom);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        ButtonModel m = getModel();
        boolean aktif = isEnabled();
        boolean sorot = aktif && m.isRollover();
        boolean tekan = aktif && m.isPressed();

        Color bg = null;
        Color fg = Tema.TEKS;
        Color garis = null;
        switch (gaya) {
            case UTAMA:
                bg = tekan ? Tema.HIJAU_GELAP.darker() : sorot ? Tema.HIJAU_GELAP : Tema.HIJAU;
                fg = Color.WHITE;
                break;
            case SEKUNDER:
                if (terpilih) {
                    bg = sorot ? Tema.HIJAU_GELAP : Tema.HIJAU;
                    fg = Color.WHITE;
                } else {
                    bg = sorot || tekan ? new Color(0xC8E3CF) : Tema.HIJAU_MUDA;
                    fg = Tema.HIJAU_GELAP;
                }
                break;
            case OUTLINE:
                bg = sorot ? new Color(0xF1F7F3) : Color.WHITE;
                garis = sorot ? Tema.HIJAU : Tema.GARIS_TEBAL;
                fg = Tema.TEKS;
                break;
            case BAHAYA:
                bg = sorot ? new Color(0xF7D1D1) : Tema.BAHAYA_MUDA;
                fg = Tema.BAHAYA;
                break;
            case MENU:
            default:
                if (terpilih) {
                    bg = Tema.HIJAU;
                    fg = Color.WHITE;
                } else {
                    bg = sorot ? Tema.HIJAU_MUDA : null;
                    fg = Tema.TEKS;
                }
                break;
        }
        if (!aktif) {
            if (gaya == Gaya.UTAMA) {
                bg = new Color(0xB9C7BE);
                fg = Color.WHITE;
            } else {
                bg = new Color(0xF1F3F2);
                fg = new Color(0x9CA3AF);
                garis = null;
            }
        }

        int w = getWidth();
        int h = getHeight();
        if (bg != null) {
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
        }
        if (garis != null) {
            g2.setColor(garis);
            g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = rataKiri ? getInsets().left : (w - fm.stringWidth(getText())) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(fg);
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
