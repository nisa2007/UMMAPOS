package tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import kontrol.KontrolKategori;
import kontrol.KontrolPromo;
import kontrol.KontrolTransaksi;
import kontrol.PusatPerubahan;
import model.ItemKeranjang;
import model.Kategori;
import model.MetodeBayar;
import model.Pelanggan;
import model.PotonganPromo;
import model.Produk;
import model.StatusPromo;
import model.Transaksi;
import util.Format;
import util.Pengaturan;
import util.StrukTeks;

/** Layar 1: Transaksi Penjualan. Kiri: menu. Kanan: pesanan, pelanggan, dan tombol simpan. */
public class PanelTransaksi extends JPanel {

    private static final int KOLOM = 3;

    private final KontrolTransaksi kontrol;
    private final KontrolPromo promo;
    private final KontrolKategori kategoriKontrol;
    private Map<String, Kategori> infoKategori = new HashMap<String, Kategori>();

    private List<Produk> semuaProduk = new ArrayList<Produk>();
    private String kategoriAktif; // null = semua

    private final KolomBulat kolomCari = new KolomBulat("Cari menu...");
    private final JPanel barisKategori = new JPanel();
    private final JPanel grid = new JPanel(new GridLayout(0, KOLOM, 16, 16));

    private final KolomBulat kolomPelanggan = new KolomBulat("Nama atau No. HP");
    private final JLabel labelPelanggan = Tema.label(" ", Font.PLAIN, 12, Tema.TEKS_REDUP);
    private final JLabel labelPromo = Tema.label(" ", Font.BOLD, 12, Tema.HIJAU_GELAP);
    private final PanelGulir daftarItem = new PanelGulir();
    private final JLabel labelJumlahItem = Tema.label("0", Font.PLAIN, 13, Tema.TEKS);
    private final JLabel labelTotal = Tema.label("Rp 0", Font.BOLD, 20, Tema.HIJAU_GELAP);
    private final JLabel labelSubtotal = Tema.label("Rp 0", Font.PLAIN, 13, Tema.TEKS);
    private final JLabel labelNamaPromo = Tema.label(" ", Font.BOLD, 13, Tema.HIJAU_GELAP);
    private final JLabel labelNilaiPromo = Tema.label(" ", Font.BOLD, 13, Tema.HIJAU_GELAP);
    private final JPanel barisSubtotal = new JPanel(new BorderLayout());
    private final JPanel barisPromo = new JPanel(new BorderLayout());
    private final TombolBulat tombolSimpan = new TombolBulat("Simpan Transaksi", TombolBulat.Gaya.UTAMA);
    private final TombolBulat tombolBatal = new TombolBulat("Batal", TombolBulat.Gaya.OUTLINE);
    private final TombolBulat tombolCetakUlang = new TombolBulat("Cetak Ulang", TombolBulat.Gaya.OUTLINE);
    private List<String> strukTerakhir;
    private int idStrukTerakhir;

    // pembayaran
    private final TombolBulat[] tombolMetode = new TombolBulat[MetodeBayar.values().length];
    private final JPanel barisMetode = new JPanel(new GridLayout(1, MetodeBayar.values().length, 6, 0));
    private final JPanel panelTunai = new JPanel(new BorderLayout(8, 0));
    private final KolomBulat kolomUang = new KolomBulat("Uang diterima (kosong = uang pas)");
    private final JLabel labelKembalian = Tema.label(" ", Font.BOLD, 13, Tema.HIJAU_GELAP);
    private int totalSaatIni; // disimpan agar tidak menghitung ulang promo di setiap ketikan

    public PanelTransaksi(KontrolTransaksi kontrol, KontrolPromo promo, KontrolKategori kategoriKontrol,
            PusatPerubahan pusat) {
        this.kontrol = kontrol;
        this.promo = promo;
        this.kategoriKontrol = kategoriKontrol;
        setOpaque(false);
        setLayout(new BorderLayout(20, 0));
        add(bangunKiri(), BorderLayout.CENTER);
        add(bangunKanan(), BorderLayout.EAST);

        muatProduk();
        segarkanKeranjang();
        segarkanPelanggan();
        segarkanPembayaran();
        pusat.daftar(PusatPerubahan.Topik.PROMO, this::segarkanPelanggan);
        pusat.daftar(PusatPerubahan.Topik.MENU, this::muatUlangMenu);
        pusat.daftar(PusatPerubahan.Topik.PROMO_HARIAN, this::segarkanKeranjang);
    }

    // =====================================================================
    //  SISI KIRI: pencarian, kategori, kartu menu
    // =====================================================================
    private JComponent bangunKiri() {
        JPanel kiri = new JPanel(new BorderLayout(0, 16));
        kiri.setOpaque(false);

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        kolomCari.setAlignmentX(Component.LEFT_ALIGNMENT);
        kolomCari.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        kolomCari.setPreferredSize(new Dimension(100, 40));
        kolomCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { segarkanGrid(); }
            public void removeUpdate(DocumentEvent e) { segarkanGrid(); }
            public void changedUpdate(DocumentEvent e) { segarkanGrid(); }
        });
        barisKategori.setOpaque(false);
        barisKategori.setLayout(new BoxLayout(barisKategori, BoxLayout.X_AXIS));
        JScrollPane gulirKategori = new JScrollPane(barisKategori, JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        gulirKategori.setBorder(null);
        gulirKategori.setOpaque(false);
        gulirKategori.getViewport().setOpaque(false);
        gulirKategori.getHorizontalScrollBar().setUnitIncrement(24);
        gulirKategori.setAlignmentX(Component.LEFT_ALIGNMENT);
        gulirKategori.setPreferredSize(new Dimension(100, 112));
        gulirKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        atas.add(kolomCari);
        atas.add(Box.createVerticalStrut(14));
        atas.add(gulirKategori);
        kiri.add(atas, BorderLayout.NORTH);

        PanelGulir isi = new PanelGulir();
        isi.setLayout(new BorderLayout());
        grid.setOpaque(false);
        isi.add(grid, BorderLayout.NORTH);
        JScrollPane gulir = new JScrollPane(isi, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.setBorder(null);
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.getVerticalScrollBar().setUnitIncrement(24);
        kiri.add(gulir, BorderLayout.CENTER);
        return kiri;
    }

    private void muatProduk() {
        try {
            semuaProduk = kontrol.daftarProduk();
        } catch (RuntimeException ex) {
            semuaProduk = new ArrayList<Produk>();
            Tema.galat(this, ex);
        }
        muatInfoKategori();
        segarkanKategori();
        segarkanGrid();
    }

    /** Ikon kategori. Bila gagal dibaca (mis. skrip migrasi belum dijalankan), kartu memakai ikon otomatis. */
    private void muatInfoKategori() {
        infoKategori = new HashMap<String, Kategori>();
        try {
            for (Kategori k : kategoriKontrol.semua()) {
                infoKategori.put(k.getNama().toLowerCase(), k);
            }
        } catch (RuntimeException ex) {
            // tetap tampil tanpa ikon khusus
        }
    }

    private void segarkanKategori() {
        barisKategori.removeAll();
        Map<String, Integer> hitung = new TreeMap<String, Integer>(String.CASE_INSENSITIVE_ORDER);
        for (Produk p : semuaProduk) {
            Integer n = hitung.get(p.getKategori());
            hitung.put(p.getKategori(), n == null ? 1 : n + 1);
        }
        if (kategoriAktif != null && !hitung.containsKey(kategoriAktif)) {
            kategoriAktif = null;
        }
        barisKategori.add(kartu("Semua", semuaProduk.size() + " menu", null, null));
        for (Map.Entry<String, Integer> e : hitung.entrySet()) {
            Kategori info = infoKategori.get(e.getKey().toLowerCase());
            if (info == null) {
                info = new Kategori(e.getKey(), null, null, e.getValue());
            }
            barisKategori.add(Box.createHorizontalStrut(10));
            barisKategori.add(kartu(e.getKey(), e.getValue() + " menu", info, e.getKey()));
        }
        barisKategori.revalidate();
        barisKategori.repaint();
    }

    private KartuKategori kartu(String label, String keterangan, Kategori info, final String nilai) {
        boolean aktif = nilai == null ? kategoriAktif == null : nilai.equalsIgnoreCase(kategoriAktif);
        return new KartuKategori(label, keterangan, info, aktif, () -> {
            kategoriAktif = nilai;
            segarkanKategori();
            segarkanGrid();
        });
    }

    private void segarkanGrid() {
        grid.removeAll();
        String kata = kolomCari.getText().trim().toLowerCase();
        int n = 0;
        for (Produk p : semuaProduk) {
            if (kategoriAktif != null && !kategoriAktif.equalsIgnoreCase(p.getKategori())) {
                continue;
            }
            if (!kata.isEmpty() && !p.getNama().toLowerCase().contains(kata)) {
                continue;
            }
            grid.add(new KartuProduk(p, kontrol.jumlahDiKeranjang(p.getKode()), this::tambah, this::ubah));
            n++;
        }
        if (n == 0) {
            JLabel kosong = Tema.label("Menu tidak ditemukan", Font.PLAIN, 13, Tema.TEKS_REDUP);
            kosong.setHorizontalAlignment(SwingConstants.LEFT);
            grid.add(kosong);
            n = 1;
        }
        // lengkapi baris agar lebar kartu tetap sama
        for (int i = n; i % KOLOM != 0; i++) {
            JPanel kosong = new JPanel();
            kosong.setOpaque(false);
            grid.add(kosong);
        }
        grid.revalidate();
        grid.repaint();
    }

    private void tambah(Produk p) {
        try {
            kontrol.tambah(p);
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
        segarkanKeranjang();
    }

    private void ubah(Produk p, Integer jumlah) {
        try {
            kontrol.ubahJumlah(p.getKode(), jumlah);
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
        segarkanKeranjang();
    }

    /** Dipanggil saat daftar menu atau stok berubah (juga setelah transaksi tersimpan). */
    private void muatUlangMenu() {
        muatProduk();
        segarkanKeranjang();
    }

    // =====================================================================
    //  SISI KANAN: pesanan
    // =====================================================================
    private JComponent bangunKanan() {
        PanelBulat kanan = new PanelBulat(Color.WHITE, 24, 5);
        kanan.setLayout(new BorderLayout(0, 12));
        kanan.setIsi(16);
        kanan.setPreferredSize(new Dimension(360, 10));

        // --- atas: judul + pelanggan ---
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = Tema.label("Pesanan Baru", Font.BOLD, 20, Tema.TEKS);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel ket = Tema.label("Pelanggan (opsional, untuk struk promo)", Font.PLAIN, 12, Tema.TEKS_REDUP);
        ket.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel baris = new JPanel(new BorderLayout(8, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        kolomPelanggan.setPreferredSize(new Dimension(100, 40));
        kolomPelanggan.addActionListener(e -> cariPelanggan());
        TombolBulat cari = new TombolBulat("Cari / Tambah", TombolBulat.Gaya.SEKUNDER);
        cari.addActionListener(e -> cariPelanggan());
        baris.add(kolomPelanggan, BorderLayout.CENTER);
        baris.add(cari, BorderLayout.EAST);

        labelPelanggan.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelPromo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel barisJudul = new JPanel(new BorderLayout());
        barisJudul.setOpaque(false);
        barisJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisJudul.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        tombolCetakUlang.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        tombolCetakUlang.setRadius(12);
        tombolCetakUlang.setEnabled(false);
        tombolCetakUlang.addActionListener(e -> tampilkanStruk());
        barisJudul.add(judul, BorderLayout.WEST);
        barisJudul.add(tombolCetakUlang, BorderLayout.EAST);
        atas.add(barisJudul);
        atas.add(Box.createVerticalStrut(10));
        atas.add(ket);
        atas.add(Box.createVerticalStrut(6));
        atas.add(baris);
        atas.add(Box.createVerticalStrut(8));
        atas.add(labelPelanggan);
        atas.add(Box.createVerticalStrut(2));
        atas.add(labelPromo);
        kanan.add(atas, BorderLayout.NORTH);

        // --- tengah: daftar item ---
        daftarItem.setLayout(new BoxLayout(daftarItem, BoxLayout.Y_AXIS));
        JScrollPane gulir = new JScrollPane(daftarItem, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.setBorder(null);
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.getVerticalScrollBar().setUnitIncrement(24);
        kanan.add(gulir, BorderLayout.CENTER);

        // --- bawah: total + tombol ---
        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        bawah.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS));

        JPanel barisJumlah = new JPanel(new BorderLayout());
        barisJumlah.setOpaque(false);
        barisJumlah.setBorder(new EmptyBorder(12, 0, 2, 0));
        barisJumlah.add(Tema.label("Jumlah item", Font.PLAIN, 13, Tema.TEKS_REDUP), BorderLayout.WEST);
        barisJumlah.add(labelJumlahItem, BorderLayout.EAST);

        barisSubtotal.setOpaque(false);
        barisSubtotal.setBorder(new EmptyBorder(0, 0, 2, 0));
        barisSubtotal.add(Tema.label("Subtotal", Font.PLAIN, 13, Tema.TEKS_REDUP), BorderLayout.WEST);
        barisSubtotal.add(labelSubtotal, BorderLayout.EAST);
        barisSubtotal.setVisible(false);
        barisPromo.setOpaque(false);
        barisPromo.setBorder(new EmptyBorder(0, 0, 2, 0));
        barisPromo.add(labelNamaPromo, BorderLayout.WEST);
        barisPromo.add(labelNilaiPromo, BorderLayout.EAST);
        barisPromo.setVisible(false);

        JPanel barisTotal = new JPanel(new BorderLayout());
        barisTotal.setOpaque(false);
        barisTotal.setBorder(new EmptyBorder(0, 0, 12, 0));
        barisTotal.add(Tema.label("Total", Font.BOLD, 15, Tema.TEKS), BorderLayout.WEST);
        barisTotal.add(labelTotal, BorderLayout.EAST);

        // --- metode bayar ---
        JLabel labelBayar = Tema.label("Metode bayar", Font.PLAIN, 12, Tema.TEKS_REDUP);
        labelBayar.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisMetode.setOpaque(false);
        barisMetode.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisMetode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        MetodeBayar[] semuaMetode = MetodeBayar.values();
        for (int i = 0; i < semuaMetode.length; i++) {
            final MetodeBayar m = semuaMetode[i];
            TombolBulat t = new TombolBulat(m.getLabel(), TombolBulat.Gaya.SEKUNDER);
            t.setRadius(12);
            t.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 6, 8, 6));
            t.addActionListener(e -> {
                kontrol.setMetode(m);
                segarkanPembayaran();
            });
            tombolMetode[i] = t;
            barisMetode.add(t);
        }
        kolomUang.setPreferredSize(new Dimension(100, 38));
        kolomUang.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { segarkanKembalian(); }
            public void removeUpdate(DocumentEvent e) { segarkanKembalian(); }
            public void changedUpdate(DocumentEvent e) { segarkanKembalian(); }
        });
        TombolBulat pas = new TombolBulat("Uang Pas", TombolBulat.Gaya.OUTLINE);
        pas.setRadius(12);
        pas.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
        pas.addActionListener(e -> kolomUang.setText(totalSaatIni > 0 ? String.valueOf(totalSaatIni) : ""));
        panelTunai.setOpaque(false);
        panelTunai.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelTunai.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        panelTunai.add(kolomUang, BorderLayout.CENTER);
        panelTunai.add(pas, BorderLayout.EAST);
        labelKembalian.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel panelBayar = new JPanel();
        panelBayar.setOpaque(false);
        panelBayar.setLayout(new BoxLayout(panelBayar, BoxLayout.Y_AXIS));
        panelBayar.setBorder(new EmptyBorder(0, 0, 8, 0));
        panelBayar.add(labelBayar);
        panelBayar.add(Box.createVerticalStrut(4));
        panelBayar.add(barisMetode);
        panelBayar.add(Box.createVerticalStrut(6));
        panelBayar.add(panelTunai);
        panelBayar.add(Box.createVerticalStrut(4));
        panelBayar.add(labelKembalian);

        JPanel tombol = new JPanel(new GridLayout(1, 2, 10, 0));
        tombol.setOpaque(false);
        tombolSimpan.setPreferredSize(new Dimension(10, 44));
        tombolBatal.setPreferredSize(new Dimension(10, 44));
        tombolBatal.addActionListener(e -> batal());
        tombolSimpan.addActionListener(e -> simpan());
        tombol.add(tombolBatal);
        tombol.add(tombolSimpan);

        for (JComponent c : new JComponent[] {barisJumlah, barisSubtotal, barisPromo, barisTotal, panelBayar, tombol}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            bawah.add(c);
        }
        kanan.add(bawah, BorderLayout.SOUTH);
        return kanan;
    }

    private void segarkanKeranjang() {
        daftarItem.removeAll();
        List<ItemKeranjang> item = kontrol.getKeranjang();
        if (item.isEmpty()) {
            JLabel kosong = Tema.label("Belum ada menu dipilih", Font.PLAIN, 13, Tema.TEKS_REDUP);
            kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
            daftarItem.add(Box.createVerticalStrut(20));
            daftarItem.add(kosong);
        }
        for (ItemKeranjang it : item) {
            JComponent baris = barisItem(it);
            baris.setAlignmentX(Component.LEFT_ALIGNMENT);
            daftarItem.add(baris);
            daftarItem.add(Box.createVerticalStrut(8));
        }
        daftarItem.revalidate();
        daftarItem.repaint();

        labelJumlahItem.setText(String.valueOf(kontrol.jumlahItem()));
        PotonganPromo potongan = kontrol.getPotongan();
        int subtotal = kontrol.getSubtotal();
        barisSubtotal.setVisible(potongan != null);
        barisPromo.setVisible(potongan != null);
        if (potongan != null) {
            labelSubtotal.setText(Format.rupiah(subtotal));
            labelNamaPromo.setText(potongan.getNama());
            labelNilaiPromo.setText("-" + Format.rupiah(potongan.getJumlah()));
        }
        totalSaatIni = Math.max(0, subtotal - (potongan == null ? 0 : potongan.getJumlah()));
        labelTotal.setText(Format.rupiah(totalSaatIni));
        tombolSimpan.setEnabled(!kontrol.isKosong());
        tombolBatal.setEnabled(!kontrol.isKosong() || kontrol.getPelanggan() != null);
        segarkanKembalian();
        segarkanGrid();
    }

    private JComponent barisItem(final ItemKeranjang it) {
        PanelBulat baris = new PanelBulat(Tema.LATAR_BARIS, 14);
        baris.setLayout(new BorderLayout(8, 0));
        baris.setBorder(new EmptyBorder(8, 12, 8, 10));
        baris.setPreferredSize(new Dimension(10, 58));
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel nama = Tema.label(it.getProduk().getNama(), Font.BOLD, 13, Tema.TEKS);
        JLabel sub = Tema.label(Format.rupiah(it.getSubtotal()), Font.BOLD, 12, Tema.HIJAU_GELAP);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(Box.createVerticalGlue());
        info.add(nama);
        info.add(sub);
        info.add(Box.createVerticalGlue());
        baris.add(info, BorderLayout.CENTER);

        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        stepper.setOpaque(false);
        TombolBulat kurang = TombolBulat.kecil("-");
        TombolBulat tambah = TombolBulat.kecil("+");
        JLabel angka = Tema.label(String.valueOf(it.getJumlah()), Font.BOLD, 14, Tema.TEKS);
        angka.setPreferredSize(new Dimension(22, 28));
        angka.setHorizontalAlignment(SwingConstants.CENTER);
        kurang.addActionListener(e -> ubah(it.getProduk(), it.getJumlah() - 1));
        tambah.addActionListener(e -> ubah(it.getProduk(), it.getJumlah() + 1));
        stepper.add(kurang);
        stepper.add(angka);
        stepper.add(tambah);
        baris.add(stepper, BorderLayout.EAST);
        return baris;
    }

    // =====================================================================
    //  PELANGGAN
    // =====================================================================
    private void cariPelanggan() {
        String kata = kolomPelanggan.getText().trim();
        try {
            if (kata.isEmpty()) {
                kontrol.setPelanggan(null);
                segarkanPelanggan();
                return;
            }
            List<Pelanggan> hasil = kontrol.cariPelanggan(kata);
            Pelanggan pilih;
            if (hasil.isEmpty()) {
                int j = JOptionPane.showConfirmDialog(this,
                        "Pelanggan \"" + kata + "\" belum terdaftar.\nDaftarkan sebagai pelanggan baru?",
                        "Pelanggan baru", JOptionPane.YES_NO_OPTION);
                if (j != JOptionPane.YES_OPTION) {
                    return;
                }
                pilih = formPelangganBaru(kata);
                if (pilih == null) {
                    return;
                }
            } else if (hasil.size() == 1) {
                pilih = hasil.get(0);
            } else {
                Object o = JOptionPane.showInputDialog(this, "Pilih pelanggan:", "Pelanggan",
                        JOptionPane.QUESTION_MESSAGE, null, hasil.toArray(), hasil.get(0));
                if (o == null) {
                    return;
                }
                pilih = (Pelanggan) o;
            }
            kontrol.setPelanggan(pilih);
            kolomPelanggan.setText("");
            segarkanPelanggan();
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    private Pelanggan formPelangganBaru(String kata) {
        boolean angka = kata.replaceAll("[\\s+\\-]", "").matches("[0-9]+");
        KolomBulat nama = new KolomBulat("Nama pelanggan");
        KolomBulat hp = new KolomBulat("08xxxxxxxxxx");
        if (angka) {
            hp.setText(kata);
        } else {
            nama.setText(kata);
        }
        JPanel form = Tema.formulir(new String[] {"Nama", "No. HP"}, new JComponent[] {nama, hp});
        int j = JOptionPane.showConfirmDialog(this, form, "Pelanggan Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (j != JOptionPane.OK_OPTION) {
            return null;
        }
        return kontrol.daftarkanPelanggan(nama.getText(), hp.getText());
    }

    /** Memperbarui label pelanggan dan status struk (juga dipanggil saat topik PROMO berubah). */
    private void segarkanPelanggan() {
        Pelanggan p = kontrol.getPelanggan();
        if (p == null) {
            labelPelanggan.setText("Tanpa pelanggan: struk promo tidak dihitung");
            labelPromo.setText(" ");
            return;
        }
        labelPelanggan.setText(p.getNama() + "  |  " + p.getNoHp());
        try {
            StatusPromo s = promo.status(p);
            labelPromo.setText("Struk: " + s.getJumlahStruk() + " dari " + s.getSyarat()
                    + (s.isLayak() ? "  |  berhak " + promo.getAturan().getHadiah().toLowerCase() : ""));
        } catch (RuntimeException ex) {
            labelPromo.setText("Status struk tidak dapat dimuat");
        }
        tombolBatal.setEnabled(true);
    }

    // =====================================================================
    //  PEMBAYARAN
    // =====================================================================
    /** Menandai metode yang dipilih dan menampilkan kolom uang hanya untuk tunai. */
    private void segarkanPembayaran() {
        MetodeBayar m = kontrol.getMetode();
        MetodeBayar[] semua = MetodeBayar.values();
        for (int i = 0; i < semua.length; i++) {
            tombolMetode[i].setTerpilih(semua[i] == m);
        }
        boolean tunai = m == MetodeBayar.TUNAI;
        panelTunai.setVisible(tunai);
        labelKembalian.setVisible(tunai);
        segarkanKembalian();
        revalidate();
        repaint();
    }

    /** Menampilkan kembalian, atau kekurangan bila uang yang diketik belum cukup. */
    private void segarkanKembalian() {
        if (kontrol.getMetode() != MetodeBayar.TUNAI) {
            return;
        }
        String teks = kolomUang.getText().trim();
        if (teks.isEmpty()) {
            labelKembalian.setForeground(Tema.TEKS_REDUP);
            labelKembalian.setText(totalSaatIni > 0 ? "Uang pas, tanpa kembalian" : " ");
            return;
        }
        try {
            int uang = Format.parseBulat(teks, "Uang diterima");
            if (uang >= totalSaatIni) {
                labelKembalian.setForeground(Tema.HIJAU_GELAP);
                labelKembalian.setText("Kembalian: " + Format.rupiah(uang - totalSaatIni));
            } else {
                labelKembalian.setForeground(Tema.BAHAYA);
                labelKembalian.setText("Uang kurang " + Format.rupiah(totalSaatIni - uang));
            }
        } catch (IllegalArgumentException ex) {
            labelKembalian.setForeground(Tema.BAHAYA);
            labelKembalian.setText("Masukkan angka saja, contoh 50000");
        }
    }

    // =====================================================================
    //  SIMPAN / BATAL
    // =====================================================================
    private void simpan() {
        Pelanggan p = kontrol.getPelanggan();
        try {
            String uang = kolomUang.getText().trim();
            kontrol.setUangDiterima(uang.isEmpty() ? null : Format.parseBulat(uang, "Uang diterima"));
            Transaksi t = kontrol.simpan();

            // struk dibuat dari data yang baru tersimpan; status promo sudah memuat struk terbaru
            StatusPromo status = null;
            if (p != null) {
                try {
                    status = promo.status(p);
                } catch (RuntimeException ex) {
                    status = null;
                }
            }
            int kolom = StrukTeks.kolomUntuk(Pengaturan.angka("struk.lebar_mm", 58));
            strukTerakhir = StrukTeks.susun(t, kontrol.getPengguna().getNama(), p, status, kolom);
            idStrukTerakhir = t.getId();
            tombolCetakUlang.setEnabled(true);
            kolomUang.setText("");
            segarkanPembayaran();

            segarkanKeranjang();
            segarkanPelanggan();
            tampilkanStruk();
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
            muatUlangMenu(); // stok mungkin berubah; tampilkan angka terbaru
        }
    }

    /** Pratinjau struk terakhir dengan pilihan cetak (dipakai setelah simpan dan oleh Cetak Ulang). */
    private void tampilkanStruk() {
        if (strukTerakhir == null) {
            return;
        }
        javax.swing.JTextArea teks = new javax.swing.JTextArea(String.join("\n", strukTerakhir));
        teks.setEditable(false);
        teks.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        teks.setBackground(new Color(0xFFFEF8));
        teks.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane gulir = new JScrollPane(teks);
        gulir.setPreferredSize(new Dimension(
                Math.max(320, teks.getPreferredSize().width + 40), 380));

        Object[] pilihan = {"Cetak Struk", "Tutup"};
        int j = JOptionPane.showOptionDialog(this, gulir, "Transaksi #" + idStrukTerakhir + " tersimpan",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, pilihan, pilihan[0]);
        if (j != 0) {
            return;
        }
        try {
            PencetakStruk.cetak("Struk UMMAPOS #" + idStrukTerakhir, strukTerakhir,
                    Pengaturan.angka("struk.lebar_mm", 58));
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    private void batal() {
        kontrol.batal();
        kolomUang.setText("");
        kolomPelanggan.setText("");
        segarkanKeranjang();
        segarkanPelanggan();
        segarkanPembayaran();
    }
}
