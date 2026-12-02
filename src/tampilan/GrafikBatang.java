package tampilan;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import model.ProdukTerlaris;

/** Batang horizontal untuk produk terlaris. */
public class GrafikBatang extends JComponent {

    private List<ProdukTerlaris> data = new ArrayList<ProdukTerlaris>();

    public void atur(List<ProdukTerlaris> data) {
        this.data = data;
        setPreferredSize(new Dimension(100, Math.max(1, data.size()) * 38 + 4));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Tema.font(Font.PLAIN, 13));
        FontMetrics fm = g2.getFontMetrics();

        if (data.isEmpty()) {
            g2.setColor(Tema.TEKS_REDUP);
            g2.drawString("Belum ada penjualan pada periode ini", 0, fm.getAscent() + 8);
            g2.dispose();
            return;
        }
        int max = 1;
        for (ProdukTerlaris p : data) {
            max = Math.max(max, p.getJumlah());
        }
        int kolomNama = 150;
        int kolomAngka = 70;
        int lebar = Math.max(40, getWidth() - kolomNama - kolomAngka);
        for (int i = 0; i < data.size(); i++) {
            ProdukTerlaris p = data.get(i);
            int y = i * 38;
            int tinggi = 22;
            int yBatang = y + (38 - tinggi) / 2;
            g2.setColor(Tema.TEKS);
            g2.drawString(p.getNama(), 0, yBatang + (tinggi - fm.getHeight()) / 2 + fm.getAscent());
            g2.setColor(Tema.LATAR_BARIS);
            g2.fillRoundRect(kolomNama, yBatang, lebar, tinggi, 12, 12);
            g2.setColor(Tema.GARIS);
            g2.drawRoundRect(kolomNama, yBatang, lebar, tinggi, 12, 12);
            int isi = Math.max(tinggi, (int) ((long) lebar * p.getJumlah() / max));
            g2.setColor(Tema.HIJAU);
            g2.fillRoundRect(kolomNama, yBatang, isi, tinggi, 12, 12);
            g2.setColor(Tema.TEKS);
            String angka = p.getJumlah() + " porsi";
            g2.drawString(angka, kolomNama + lebar + 12, yBatang + (tinggi - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}
