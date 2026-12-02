package tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.Produk;
import util.Format;

/** Kartu satu menu: foto, harga, sisa stok, dan tombol Tambah / stepper / status Habis. */
public class KartuProduk extends PanelBulat {

    public KartuProduk(final Produk produk, final int jumlah, final Consumer<Produk> tambah,
            final BiConsumer<Produk, Integer> ubah) {
        super(Color.WHITE, 22, 4);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setIsi(10, 10, 12, 10);
        setPreferredSize(new Dimension(200, 262));
        if (jumlah > 0) {
            setGaris(Tema.HIJAU);
        }

        FotoProduk foto = new FotoProduk(produk, 100, 112, 16);
        foto.setAlignmentX(Component.LEFT_ALIGNMENT);
        foto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

        JLabel nama = Tema.label(produk.getNama(), Font.BOLD, 14, Tema.TEKS);
        JLabel kategori = Tema.label(produk.getKategori(), Font.PLAIN, 12, Tema.TEKS_REDUP);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        kategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        // baris harga (kiri) dan sisa stok (kanan)
        JPanel barisHarga = new JPanel(new BorderLayout());
        barisHarga.setOpaque(false);
        barisHarga.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisHarga.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        barisHarga.add(Tema.label(Format.rupiah(produk.getHarga()), Font.BOLD, 14, Tema.HIJAU_GELAP), BorderLayout.WEST);
        if (!produk.isHabis()) {
            boolean sedikit = produk.getStok() <= 5;
            JLabel stok = Tema.label((sedikit ? "Sisa " : "Stok ") + produk.getStok(),
                    sedikit ? Font.BOLD : Font.PLAIN, 12, sedikit ? Tema.BAHAYA : Tema.TEKS_REDUP);
            stok.setHorizontalAlignment(SwingConstants.RIGHT);
            barisHarga.add(stok, BorderLayout.EAST);
        }

        add(foto);
        add(Box.createVerticalStrut(8));
        add(nama);
        add(kategori);
        add(Box.createVerticalStrut(2));
        add(barisHarga);
        add(Box.createVerticalGlue());

        if (produk.isHabis()) {
            TombolBulat habis = new TombolBulat("Habis", TombolBulat.Gaya.SEKUNDER);
            habis.setRadius(12);
            habis.setEnabled(false);
            habis.setAlignmentX(Component.LEFT_ALIGNMENT);
            habis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            add(habis);
        } else if (jumlah > 0) {
            JPanel stepper = new JPanel(new BorderLayout(8, 0));
            stepper.setOpaque(false);
            TombolBulat kurang = TombolBulat.kecil("-");
            TombolBulat tambahan = TombolBulat.kecil("+");
            tambahan.setEnabled(jumlah < produk.getStok()); // tidak bisa melebihi stok
            JLabel angka = Tema.label(String.valueOf(jumlah), Font.BOLD, 14, Tema.TEKS);
            angka.setHorizontalAlignment(SwingConstants.CENTER);
            kurang.addActionListener(e -> ubah.accept(produk, jumlah - 1));
            tambahan.addActionListener(e -> ubah.accept(produk, jumlah + 1));
            stepper.add(kurang, BorderLayout.WEST);
            stepper.add(angka, BorderLayout.CENTER);
            stepper.add(tambahan, BorderLayout.EAST);
            stepper.setAlignmentX(Component.LEFT_ALIGNMENT);
            stepper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            add(stepper);
        } else {
            TombolBulat btn = new TombolBulat("Tambah ke Pesanan", TombolBulat.Gaya.SEKUNDER);
            btn.setRadius(12);
            btn.addActionListener(e -> tambah.accept(produk));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            add(btn);
        }
    }
}
