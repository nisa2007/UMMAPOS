package tampilan;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import model.Kategori;
import util.Gambar;

/** Ikon kategori bergaya garis, digambar dengan kode (vektor) sehingga tajam di ukuran apa pun. */
public final class IkonKategori {

    private IkonKategori() {
    }

    /** Menggambar ikon sebuah kategori: gambar unggahan bila ada, selain itu ikon bawaan. null = ikon "Semua". */
    public static void lukisKategori(Graphics2D g0, Kategori k, int x, int y, int ukuran, Color warna) {
        if (k == null) {
            lukis(g0, "semua", x, y, ukuran, warna);
            return;
        }
        BufferedImage im = k.adaGambar() ? Gambar.urai(k.getGambar()) : null;
        if (im == null) {
            lukis(g0, k.ikonEfektif(), x, y, ukuran, warna);
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        double skala = Math.min((double) ukuran / im.getWidth(), (double) ukuran / im.getHeight());
        int w = (int) Math.round(im.getWidth() * skala);
        int h = (int) Math.round(im.getHeight() * skala);
        g.drawImage(im, x + (ukuran - w) / 2, y + (ukuran - h) / 2, w, h, null);
        g.dispose();
    }

    /** Ikon bawaan menurut kode: dimsum, kebab, minuman, kue, nasi, mie, gorengan, camilan, semua. */
    public static void lukis(Graphics2D g0, String kode, int x, int y, int ukuran, Color warna) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        g.scale(ukuran / 24.0, ukuran / 24.0); // semua koordinat di bawah memakai kisi 24 x 24
        g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Color isi = new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 48);
        g.setColor(warna);

        switch (kode == null ? "" : kode) {
            case "dimsum": {
                Path2D kubah = new Path2D.Double();
                kubah.moveTo(3, 15.5);
                kubah.curveTo(3, 8, 7, 5.5, 12, 5.5);
                kubah.curveTo(17, 5.5, 21, 8, 21, 15.5);
                kubah.closePath();
                bentuk(g, kubah, isi, warna);
                g.draw(new QuadCurve2D.Double(8, 7.8, 7, 11.5, 8.6, 15.5));
                g.draw(new Line2D.Double(12, 6.2, 12, 15.5));
                g.draw(new QuadCurve2D.Double(16, 7.8, 17, 11.5, 15.4, 15.5));
                bentuk(g, new RoundRectangle2D.Double(2.5, 17, 19, 4.5, 2.5, 2.5), isi, warna);
                break;
            }
            case "kebab": {
                AffineTransform lama = g.getTransform();
                g.rotate(-Math.PI / 4, 12, 12);
                g.draw(new Line2D.Double(1.5, 12, 22.5, 12));
                for (double bx : new double[] {5.2, 9.9, 14.6}) {
                    bentuk(g, new RoundRectangle2D.Double(bx, 7, 4, 10, 2.5, 2.5), isi, warna);
                }
                g.setTransform(lama);
                break;
            }
            case "minuman": {
                Path2D gelas = new Path2D.Double();
                gelas.moveTo(6, 8.5);
                gelas.lineTo(7.6, 21);
                gelas.lineTo(16.4, 21);
                gelas.lineTo(18, 8.5);
                gelas.closePath();
                bentuk(g, gelas, isi, warna);
                g.draw(new Line2D.Double(5, 8.5, 19, 8.5));
                Path2D sedotan = new Path2D.Double();
                sedotan.moveTo(13, 8.5);
                sedotan.lineTo(14.6, 3);
                sedotan.lineTo(18, 3);
                g.draw(sedotan);
                g.draw(new Line2D.Double(7, 13.5, 17, 13.5));
                break;
            }
            case "kue": {
                bentuk(g, new RoundRectangle2D.Double(3, 12, 18, 8.5, 3, 3), isi, warna);
                Path2D krim = new Path2D.Double();
                krim.moveTo(3, 15.5);
                krim.quadTo(5, 19, 7, 15.5);
                krim.quadTo(9, 19, 11, 15.5);
                krim.quadTo(13, 19, 15, 15.5);
                krim.quadTo(17, 19, 19, 15.5);
                krim.lineTo(21, 15.5);
                g.draw(krim);
                bentuk(g, new Ellipse2D.Double(10.1, 7.3, 3.8, 3.8), warna, warna);
                g.draw(new Line2D.Double(12, 7.3, 13.3, 4.6));
                break;
            }
            case "nasi": {
                bentuk(g, mangkuk(13), isi, warna);
                Path2D nasi = new Path2D.Double();
                nasi.moveTo(5.2, 13);
                nasi.curveTo(5.2, 6.5, 9, 5, 12, 5);
                nasi.curveTo(15, 5, 18.8, 6.5, 18.8, 13);
                g.draw(nasi);
                g.draw(new Line2D.Double(9, 22.2, 15, 22.2));
                g.fill(new Ellipse2D.Double(9.0, 8.6, 1.3, 1.3));
                g.fill(new Ellipse2D.Double(12.4, 7.6, 1.3, 1.3));
                g.fill(new Ellipse2D.Double(14.2, 10.4, 1.3, 1.3));
                g.fill(new Ellipse2D.Double(10.8, 11.0, 1.3, 1.3));
                break;
            }
            case "mie": {
                g.draw(new Line2D.Double(14.2, 2.5, 10.6, 11.5));
                g.draw(new Line2D.Double(17.6, 3.6, 13.2, 11.5));
                bentuk(g, mangkuk(12.5), isi, warna);
                Path2D mi = new Path2D.Double();
                mi.moveTo(5.5, 12.5);
                mi.quadTo(7.5, 8.5, 9.5, 12.5);
                mi.quadTo(11.5, 16.5, 13.5, 12.5);
                mi.quadTo(15.5, 8.5, 17.5, 12.5);
                g.draw(mi);
                g.draw(new Line2D.Double(9, 22.2, 15, 22.2));
                break;
            }
            case "gorengan": {
                AffineTransform lama = g.getTransform();
                g.rotate(-Math.PI / 4, 12, 12);
                bentuk(g, new Ellipse2D.Double(8.5, 6.8, 13, 10.4), isi, warna);
                g.draw(new Line2D.Double(8.5, 12, 4.2, 12));
                g.draw(new Ellipse2D.Double(1.6, 9.5, 2.8, 2.8));
                g.draw(new Ellipse2D.Double(1.6, 11.7, 2.8, 2.8));
                g.fill(new Ellipse2D.Double(13.2, 9.6, 1.3, 1.3));
                g.fill(new Ellipse2D.Double(16.2, 12.6, 1.3, 1.3));
                g.fill(new Ellipse2D.Double(13.6, 13.0, 1.3, 1.3));
                g.setTransform(lama);
                break;
            }
            case "semua": {
                for (double[] p : new double[][] {{3.5, 3.5}, {13.5, 3.5}, {3.5, 13.5}, {13.5, 13.5}}) {
                    bentuk(g, new RoundRectangle2D.Double(p[0], p[1], 7, 7, 2.4, 2.4), isi, warna);
                }
                break;
            }
            default: { // camilan: kue kering
                bentuk(g, new Ellipse2D.Double(3, 3, 18, 18), isi, warna);
                for (double[] p : new double[][] {{8, 8.2}, {14.3, 7.6}, {15.4, 13.6}, {9.3, 15}, {11.7, 11.2}}) {
                    g.fill(new Ellipse2D.Double(p[0], p[1], 1.7, 1.7));
                }
                break;
            }
        }
        g.dispose();
    }

    private static Path2D mangkuk(double atas) {
        Path2D m = new Path2D.Double();
        m.moveTo(3, atas);
        m.lineTo(21, atas);
        m.curveTo(21, atas + 5.5, 17, atas + 7.5, 12, atas + 7.5);
        m.curveTo(7, atas + 7.5, 3, atas + 5.5, 3, atas);
        m.closePath();
        return m;
    }

    private static void bentuk(Graphics2D g, Shape s, Color isi, Color garis) {
        g.setColor(isi);
        g.fill(s);
        g.setColor(garis);
        g.draw(s);
    }
}
