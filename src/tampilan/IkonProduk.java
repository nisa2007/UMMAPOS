package tampilan;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;
import model.Produk;
import util.Format;
import util.Gambar;

/** Foto kecil menu untuk sel tabel. */
public class IkonProduk implements Icon {

    private final Produk produk;
    private final int lebar;
    private final int tinggi;

    public IkonProduk(Produk produk, int lebar, int tinggi) {
        this.produk = produk;
        this.lebar = lebar;
        this.tinggi = tinggi;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        FotoProduk.lukis((Graphics2D) g, Gambar.urai(produk.getGambar()), Format.inisial(produk.getNama()),
                Tema.warnaKategori(produk.getKategori()), false, x, y, lebar, tinggi, 12);
    }

    @Override
    public int getIconWidth() {
        return lebar;
    }

    @Override
    public int getIconHeight() {
        return tinggi;
    }
}
