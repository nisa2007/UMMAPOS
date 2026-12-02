package tampilan;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import model.Kategori;

/** Ikon kategori sebagai javax.swing.Icon untuk tabel dan kotak pilihan. */
public class IkonSwing implements Icon {

    private final Kategori kategori; // dipakai bila kode == null
    private final String kode;
    private final int ukuran;
    private final boolean alas;

    /** Ikon sebuah kategori (gambar unggahan atau ikon bawaan) di atas alas hijau muda. */
    public IkonSwing(Kategori kategori, int ukuran) {
        this.kategori = kategori;
        this.kode = null;
        this.ukuran = ukuran;
        this.alas = true;
    }

    /** Ikon bawaan menurut kode, tanpa alas. */
    public IkonSwing(String kode, int ukuran) {
        this.kategori = null;
        this.kode = kode;
        this.ukuran = ukuran;
        this.alas = false;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (alas) {
            g2.setColor(Tema.HIJAU_MUDA);
            g2.fillRoundRect(x, y, ukuran, ukuran, 14, 14);
            int dalam = Math.round(ukuran * 0.62f);
            int sisa = (ukuran - dalam) / 2;
            IkonKategori.lukisKategori(g2, kategori, x + sisa, y + sisa, dalam, Tema.HIJAU_GELAP);
        } else {
            IkonKategori.lukis(g2, kode, x, y, ukuran, new Color(0x4B5563));
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return ukuran;
    }

    @Override
    public int getIconHeight() {
        return ukuran;
    }
}
