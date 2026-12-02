package util;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.WeakHashMap;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

/** Mengubah berkas foto menjadi JPEG persegi kecil yang disimpan di database, dan sebaliknya. */
public final class Gambar {

    /** Sisi maksimum gambar yang disimpan (piksel). Cukup tajam untuk kartu menu. */
    public static final int SISI = 480;

    private static final Map<byte[], BufferedImage> CACHE = new WeakHashMap<byte[], BufferedImage>();

    private Gambar() {
    }

    /**
     * Membaca berkas, memotong bagian tengah menjadi persegi, mengecilkan, lalu menyandikan sebagai JPEG.
     *
     * @throws IllegalArgumentException bila berkas bukan gambar yang valid
     */
    public static byte[] dariBerkas(File berkas) {
        if (berkas.length() > 15L * 1024 * 1024) {
            throw new IllegalArgumentException("Ukuran gambar maksimal 15 MB");
        }
        BufferedImage asal;
        try {
            asal = ImageIO.read(berkas);
        } catch (IOException e) {
            throw new IllegalArgumentException("Gagal membaca gambar: " + e.getMessage());
        }
        if (asal == null) {
            throw new IllegalArgumentException("Berkas itu bukan gambar yang valid. Gunakan JPG atau PNG.");
        }
        int sisi = Math.min(asal.getWidth(), asal.getHeight());
        BufferedImage kotak = asal.getSubimage((asal.getWidth() - sisi) / 2, (asal.getHeight() - sisi) / 2, sisi, sisi);
        int keluar = Math.min(SISI, sisi);

        BufferedImage hasil = new BufferedImage(keluar, keluar, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = hasil.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.setColor(Color.WHITE); // latar putih untuk PNG transparan
        g.fillRect(0, 0, keluar, keluar);
        g.setComposite(AlphaComposite.SrcOver);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(kotak, 0, 0, keluar, keluar, null);
        g.dispose();
        return jpeg(hasil);
    }

    /** Sisi terpanjang ikon kategori yang disimpan (piksel). */
    public static final int SISI_IKON = 112;

    /**
     * Ikon kategori: gambar dikecilkan utuh (tidak dipotong) dan disimpan sebagai PNG
     * agar bagian transparan tetap transparan.
     *
     * @throws IllegalArgumentException bila berkas bukan gambar yang valid
     */
    public static byte[] ikonDariBerkas(File berkas) {
        if (berkas.length() > 15L * 1024 * 1024) {
            throw new IllegalArgumentException("Ukuran gambar maksimal 15 MB");
        }
        BufferedImage asal;
        try {
            asal = ImageIO.read(berkas);
        } catch (IOException e) {
            throw new IllegalArgumentException("Gagal membaca gambar: " + e.getMessage());
        }
        if (asal == null) {
            throw new IllegalArgumentException("Berkas itu bukan gambar yang valid. Gunakan JPG atau PNG.");
        }
        double skala = Math.min(1.0, (double) SISI_IKON / Math.max(asal.getWidth(), asal.getHeight()));
        int w = Math.max(1, (int) Math.round(asal.getWidth() * skala));
        int h = Math.max(1, (int) Math.round(asal.getHeight() * skala));

        // dikecilkan bertahap (maksimal setengah tiap langkah) agar hasil tetap halus
        BufferedImage sekarang = asal;
        int cw = asal.getWidth();
        int ch = asal.getHeight();
        while (cw / 2 >= w && ch / 2 >= h) {
            cw /= 2;
            ch /= 2;
            sekarang = ubahUkuran(sekarang, cw, ch);
        }
        sekarang = ubahUkuran(sekarang, w, h);

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ImageIO.write(sekarang, "png", bos);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new IllegalArgumentException("Gagal memproses gambar: " + e.getMessage());
        }
    }

    private static BufferedImage ubahUkuran(BufferedImage sumber, int w, int h) {
        BufferedImage hasil = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = hasil.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(sumber, 0, 0, w, h, null);
        g.dispose();
        return hasil;
    }

    private static byte[] jpeg(BufferedImage gambar) {
        ImageWriter penulis = ImageIO.getImageWritersByFormatName("jpg").next();
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
                ImageOutputStream ios = ImageIO.createImageOutputStream(bos)) {
            ImageWriteParam param = penulis.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(0.9f);
            penulis.setOutput(ios);
            penulis.write(null, new IIOImage(gambar, null, null), param);
            ios.flush();
            return bos.toByteArray();
        } catch (IOException e) {
            throw new IllegalArgumentException("Gagal memproses gambar: " + e.getMessage());
        } finally {
            penulis.dispose();
        }
    }

    /** Mengurai byte menjadi gambar (disimpan sementara agar tidak diurai berulang). Null bila kosong. */
    public static synchronized BufferedImage urai(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        BufferedImage g = CACHE.get(data);
        if (g == null) {
            try {
                g = ImageIO.read(new ByteArrayInputStream(data));
            } catch (IOException e) {
                return null;
            }
            if (g != null) {
                CACHE.put(data, g);
            }
        }
        return g;
    }
}
