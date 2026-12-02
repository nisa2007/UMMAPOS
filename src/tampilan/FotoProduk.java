package tampilan;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;
import model.Produk;
import util.Format;
import util.Gambar;

/** Foto menu bersudut membulat. Tanpa foto: latar warna kategori dengan inisial. Stok habis: tanda HABIS. */
public class FotoProduk extends JComponent {

    private BufferedImage gambar;
    private String inisial;
    private Color[] warna;
    private boolean habis;
    private final int sudut;

    public FotoProduk(Produk p, int lebar, int tinggi, int sudut) {
        this.sudut = sudut;
        this.gambar = Gambar.urai(p.getGambar());
        this.inisial = Format.inisial(p.getNama());
        this.warna = Tema.warnaKategori(p.getKategori());
        this.habis = p.isHabis();
        setPreferredSize(new Dimension(lebar, tinggi));
        setOpaque(false);
    }

    /** Untuk pratinjau di formulir. */
    public FotoProduk(int lebar, int tinggi, int sudut) {
        this.sudut = sudut;
        this.inisial = "Foto";
        this.warna = Tema.warnaKategori("");
        setPreferredSize(new Dimension(lebar, tinggi));
        setOpaque(false);
    }

    public void atur(byte[] data, String inisial, String kategori) {
        this.gambar = Gambar.urai(data);
        this.inisial = inisial;
        this.warna = Tema.warnaKategori(kategori);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        lukis((Graphics2D) g, gambar, inisial, warna, habis, 0, 0, getWidth(), getHeight(), sudut);
    }

    /** Dipakai juga oleh IkonProduk untuk tabel. */
    public static void lukis(Graphics2D g, BufferedImage gambar, String inisial, Color[] warna, boolean habis,
            int x, int y, int w, int h, int sudut) {
        if (w <= 0 || h <= 0) {
            return;
        }
        // Kanvas dibuat sesuai resolusi layar sebenarnya (mis. layar Windows 125% atau 150%).
        // Tanpa ini kanvas kecil diperbesar oleh Java dan hasilnya buram.
        AffineTransform tx = g.getTransform();
        double sx = Math.max(1.0, Math.hypot(tx.getScaleX(), tx.getShearY()));
        double sy = Math.max(1.0, Math.hypot(tx.getScaleY(), tx.getShearX()));
        int bw = (int) Math.ceil(w * sx);
        int bh = (int) Math.ceil(h * sy);
        BufferedImage buf = new BufferedImage(bw, bh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D b = buf.createGraphics();
        b.scale(bw / (double) w, bh / (double) h);
        b.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        b.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        b.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        b.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // bentuk topeng bersudut membulat, lalu isi hanya di dalamnya
        b.setColor(Color.BLACK);
        b.fill(new RoundRectangle2D.Float(0, 0, w, h, sudut, sudut));
        b.setComposite(AlphaComposite.SrcIn);

        if (gambar != null) {
            double skala = Math.max((double) w / gambar.getWidth(), (double) h / gambar.getHeight());
            int dw = (int) Math.ceil(gambar.getWidth() * skala);
            int dh = (int) Math.ceil(gambar.getHeight() * skala);
            b.drawImage(gambar, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
        } else {
            b.setColor(warna[0]);
            b.fillRect(0, 0, w, h);
            if (inisial != null) {
                b.setColor(warna[1]);
                b.setFont(Tema.font(Font.BOLD, Math.max(10f, Math.min(w, h) * 0.32f)));
                FontMetrics fm = b.getFontMetrics();
                b.drawString(inisial, (w - fm.stringWidth(inisial)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            }
        }

        if (habis) {
            // SrcAtop: campur dengan isi yang sudah ada di dalam topeng (SrcIn akan menimpa total)
            b.setComposite(AlphaComposite.SrcAtop);
            b.setColor(new Color(255, 255, 255, 170));
            b.fillRect(0, 0, w, h);
            String teks = "HABIS";
            b.setFont(Tema.font(Font.BOLD, Math.max(10f, Math.min(w, h) * 0.17f)));
            FontMetrics fm = b.getFontMetrics();
            int lc = fm.stringWidth(teks) + 24;
            int tc = fm.getHeight() + 8;
            b.setComposite(AlphaComposite.SrcOver);
            b.setColor(Tema.BAHAYA);
            b.fillRoundRect((w - lc) / 2, (h - tc) / 2, lc, tc, tc, tc);
            b.setColor(Color.WHITE);
            b.drawString(teks, (w - fm.stringWidth(teks)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        b.dispose();
        Graphics2D akhir = (Graphics2D) g.create();
        akhir.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        akhir.drawImage(buf, x, y, w, h, null);
        akhir.dispose();
    }
}
