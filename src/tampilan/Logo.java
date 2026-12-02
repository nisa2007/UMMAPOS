package tampilan;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.JComponent;

/**
 * Logo usaha. Urutan pencarian gambar:
 * 1. berkas logo.png di folder proyek (ganti file ini untuk mengganti logo tanpa kompilasi ulang),
 * 2. logo bawaan di dalam aplikasi (gambar/logo.png),
 * 3. bila keduanya tidak ada: lingkaran hijau berhuruf "U".
 */
public class Logo extends JComponent {

    private static BufferedImage gambar;
    private static boolean sudahDimuat;

    private BufferedImage cacheKecil; // hasil pengecilan untuk ukuran layar saat ini
    private int cacheW;
    private int cacheH;

    public Logo(int ukuran) {
        setOpaque(false);
        Dimension d = new Dimension(ukuran, ukuran);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    private static synchronized BufferedImage muat() {
        if (!sudahDimuat) {
            sudahDimuat = true;
            try {
                // folder proyek dulu, lalu folder sumber (saat dijalankan dari NetBeans)
                for (String nama : new String[] {"logo.png", "src/gambar/logo.png"}) {
                    File berkas = new File(nama);
                    if (gambar == null && berkas.isFile()) {
                        gambar = ImageIO.read(berkas);
                    }
                }
                if (gambar == null) {
                    try (InputStream in = Logo.class.getResourceAsStream("/gambar/logo.png")) {
                        if (in != null) {
                            gambar = ImageIO.read(in);
                        }
                    }
                }
            } catch (IOException e) {
                gambar = null;
            }
            if (gambar == null) {
                System.err.println("[UMMAPOS] Logo tidak ditemukan. Letakkan logo.png di folder: "
                        + new File("").getAbsolutePath());
            }
        }
        return gambar;
    }

    /** Untuk ikon jendela (pojok kiri atas dan taskbar). Null bila tidak ada logo. */
    public static Image ikonJendela() {
        return muat();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        BufferedImage asal = muat();

        if (asal == null) { // cadangan: lingkaran hijau berhuruf U
            g2.setColor(Tema.HIJAU);
            g2.fillOval(0, 0, w - 1, h - 1);
            g2.setColor(Color.WHITE);
            g2.setFont(Tema.font(Font.BOLD, w * 0.42f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("U", (w - fm.stringWidth("U")) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
            return;
        }

        // ukuran sebenarnya dalam piksel layar (memperhitungkan layar Windows 125% / 150%)
        AffineTransform tx = g2.getTransform();
        int pw = (int) Math.ceil(w * Math.max(1.0, Math.hypot(tx.getScaleX(), tx.getShearY())));
        int ph = (int) Math.ceil(h * Math.max(1.0, Math.hypot(tx.getScaleY(), tx.getShearX())));
        double skala = Math.min((double) pw / asal.getWidth(), (double) ph / asal.getHeight());
        int dw = Math.max(1, (int) Math.round(asal.getWidth() * skala));
        int dh = Math.max(1, (int) Math.round(asal.getHeight() * skala));
        if (cacheKecil == null || cacheW != dw || cacheH != dh) {
            cacheKecil = kecilkan(asal, dw, dh);
            cacheW = dw;
            cacheH = dh;
        }
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        // digambar pada ukuran logika; cacheKecil sudah berukuran piksel layar sehingga tetap tajam
        double lw = dw / (double) pw * w;
        double lh = dh / (double) ph * h;
        g2.drawImage(cacheKecil, (int) Math.round((w - lw) / 2), (int) Math.round((h - lh) / 2),
                (int) Math.round(lw), (int) Math.round(lh), null);
        g2.dispose();
    }

    /** Dikecilkan bertahap (maksimal setengah tiap langkah) agar hasilnya halus, bukan bergerigi. */
    private static BufferedImage kecilkan(BufferedImage sumber, int w, int h) {
        BufferedImage sekarang = sumber;
        int cw = sumber.getWidth();
        int ch = sumber.getHeight();
        while (cw / 2 >= w && ch / 2 >= h) {
            cw /= 2;
            ch /= 2;
            sekarang = ubah(sekarang, cw, ch);
        }
        return ubah(sekarang, w, h);
    }

    private static BufferedImage ubah(BufferedImage s, int w, int h) {
        BufferedImage hasil = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = hasil.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(s, 0, 0, w, h, null);
        g.dispose();
        return hasil;
    }
}
