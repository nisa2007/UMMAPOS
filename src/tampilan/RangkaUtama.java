package tampilan;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import kontrol.KontrolKategori;
import kontrol.KontrolLaporan;
import kontrol.KontrolPelanggan;
import kontrol.KontrolProduk;
import kontrol.KontrolPromo;
import kontrol.KontrolPromoHarian;
import kontrol.KontrolStok;
import kontrol.KontrolTransaksi;
import kontrol.PusatPerubahan;
import model.Pengguna;
import util.Format;

/** Isi jendela utama: sidebar kiri dan empat layar yang berganti lewat CardLayout. */
public class RangkaUtama extends JPanel {

    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final Map<String, TombolBulat> menu = new LinkedHashMap<String, TombolBulat>();

    public RangkaUtama(Pengguna pengguna, KontrolTransaksi transaksi, KontrolPromo promo,
            KontrolPelanggan pelanggan, KontrolProduk produk, KontrolKategori kategori, KontrolPromoHarian promoHarian,
            KontrolStok stok,
            KontrolLaporan laporan, PusatPerubahan pusat, final Runnable keluar) {
        setLayout(new BorderLayout());
        setBackground(Tema.LATAR);

        // ---- layar ----
        isi.setOpaque(false);
        isi.setBorder(new EmptyBorder(22, 22, 22, 22));
        isi.add(new PanelTransaksi(transaksi, promo, kategori, pusat), "Transaksi");
        isi.add(new PanelPelanggan(pelanggan, pusat), "Pelanggan");
        isi.add(new PanelPromo(promo, pusat), "Loyalitas");
        isi.add(new PanelStok(stok, pengguna, pusat), "Stok");
        if (pengguna.isPemilik()) {
            isi.add(new PanelMenu(produk, kategori, pusat), "Menu");
            isi.add(new PanelKategori(kategori, pusat), "Kategori");
            isi.add(new PanelPromoHarian(promoHarian, produk, pusat), "Promo Harian");
            isi.add(new PanelLaporan(laporan, pusat), "Laporan");
        }
        add(isi, BorderLayout.CENTER);
        add(bangunSidebar(pengguna, keluar), BorderLayout.WEST);

        tampilkan("Transaksi");
    }

    private JPanel bangunSidebar(Pengguna pengguna, final Runnable keluar) {
        JPanel sisi = new JPanel();
        sisi.setBackground(Color.WHITE);
        sisi.setLayout(new BoxLayout(sisi, BoxLayout.Y_AXIS));
        sisi.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.GARIS),
                new EmptyBorder(20, 16, 20, 16)));
        sisi.setPreferredSize(new Dimension(230, 10));

        // merek
        JPanel merek = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        merek.setOpaque(false);
        merek.add(new Logo(46));
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(Tema.label("UMMAPOS", Font.BOLD, 17, Tema.HIJAU_GELAP));
        teks.add(Tema.label("Cemilan Umma Faqih", Font.PLAIN, 11, Tema.TEKS_REDUP));
        merek.add(teks);
        merek.setAlignmentX(Component.LEFT_ALIGNMENT);
        merek.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        sisi.add(merek);
        sisi.add(Box.createVerticalStrut(28));

        // menu
        tambahMenu(sisi, "Transaksi");
        tambahMenu(sisi, "Pelanggan");
        tambahMenu(sisi, "Loyalitas");
        tambahMenu(sisi, "Stok");
        if (pengguna.isPemilik()) {
            tambahMenu(sisi, "Menu");
            tambahMenu(sisi, "Kategori");
            tambahMenu(sisi, "Promo Harian");
            tambahMenu(sisi, "Laporan");
        }
        sisi.add(Box.createVerticalGlue());

        // pengguna + keluar
        PanelBulat chip = new PanelBulat(Tema.HIJAU_MUDA, 18);
        chip.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        chip.add(new Avatar(Format.inisial(pengguna.getNama()), 34, Tema.HIJAU, Color.WHITE));
        JPanel d = new JPanel();
        d.setOpaque(false);
        d.setLayout(new BoxLayout(d, BoxLayout.Y_AXIS));
        String nama = pengguna.getNama().length() > 16 ? pengguna.getNama().substring(0, 15) + "..." : pengguna.getNama();
        d.add(Tema.label(nama, Font.BOLD, 13, Tema.TEKS));
        d.add(Tema.label(pengguna.isPemilik() ? "Pemilik" : "Karyawan", Font.PLAIN, 11, Tema.TEKS_REDUP));
        chip.add(d);
        chip.setAlignmentX(Component.LEFT_ALIGNMENT);
        chip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        sisi.add(chip);
        sisi.add(Box.createVerticalStrut(10));

        TombolBulat tombolKeluar = new TombolBulat("Keluar", TombolBulat.Gaya.OUTLINE);
        tombolKeluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolKeluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tombolKeluar.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) {
                w.dispose();
            }
            keluar.run();
        });
        sisi.add(tombolKeluar);
        return sisi;
    }

    private void tambahMenu(JPanel sisi, final String nama) {
        TombolBulat t = new TombolBulat(nama, TombolBulat.Gaya.MENU);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        t.addActionListener(e -> tampilkan(nama));
        menu.put(nama, t);
        sisi.add(t);
        sisi.add(Box.createVerticalStrut(6));
    }

    private void tampilkan(String nama) {
        kartu.show(isi, nama);
        for (Map.Entry<String, TombolBulat> e : menu.entrySet()) {
            e.getValue().setTerpilih(e.getKey().equals(nama));
        }
    }
}
