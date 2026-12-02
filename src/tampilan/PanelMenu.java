package tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import kontrol.KontrolKategori;
import kontrol.KontrolProduk;
import kontrol.PusatPerubahan;
import model.Kategori;
import model.Produk;
import util.Format;
import util.Gambar;

/** Layar Menu (khusus pemilik): foto, harga, stok porsi, dan status Tersedia / Habis / Nonaktif. */
public class PanelMenu extends JPanel {

    private final KontrolProduk kontrol;
    private final KontrolKategori kategoriKontrol;
    private List<Produk> semua = new ArrayList<Produk>();
    private List<Produk> tampil = new ArrayList<Produk>();

    private final KolomBulat kolomCari = new KolomBulat("Cari menu atau kategori");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"Foto", "Kode", "Menu", "Kategori", "Harga", "Stok", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel labelJumlah = Tema.label(" ", Font.PLAIN, 12, Tema.TEKS_REDUP);

    public PanelMenu(KontrolProduk kontrol, KontrolKategori kategoriKontrol, PusatPerubahan pusat) {
        this.kontrol = kontrol;
        this.kategoriKontrol = kategoriKontrol;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---- atas ----
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = Tema.judul("Data Menu");
        JLabel sub = Tema.subjudul("Kelola foto, harga, dan stok. Stok berkurang otomatis saat transaksi; stok 0 berstatus Habis.");
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        kolomCari.setPreferredSize(new Dimension(100, 42));
        kolomCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { isiTabel(); }
            public void removeUpdate(DocumentEvent e) { isiTabel(); }
            public void changedUpdate(DocumentEvent e) { isiTabel(); }
        });
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        TombolBulat tambahStok = new TombolBulat("Tambah Stok", TombolBulat.Gaya.SEKUNDER);
        TombolBulat status = new TombolBulat("Aktif / Nonaktif", TombolBulat.Gaya.OUTLINE);
        TombolBulat ubah = new TombolBulat("Ubah", TombolBulat.Gaya.OUTLINE);
        TombolBulat tambah = new TombolBulat("Tambah Menu", TombolBulat.Gaya.UTAMA);
        tambahStok.setPreferredSize(new Dimension(130, 42));
        status.setPreferredSize(new Dimension(150, 42));
        ubah.setPreferredSize(new Dimension(80, 42));
        tambah.setPreferredSize(new Dimension(140, 42));
        tambahStok.addActionListener(e -> dialogTambahStok());
        status.addActionListener(e -> ubahStatus());
        ubah.addActionListener(e -> ubahTerpilih());
        tambah.addActionListener(e -> formMenu(null));
        tombol.add(tambahStok);
        tombol.add(status);
        tombol.add(ubah);
        tombol.add(tambah);
        baris.add(kolomCari, BorderLayout.CENTER);
        baris.add(tombol, BorderLayout.EAST);

        atas.add(judul);
        atas.add(sub);
        atas.add(Box.createVerticalStrut(14));
        atas.add(baris);
        add(atas, BorderLayout.NORTH);

        // ---- tabel ----
        Tema.gayaTabel(tabel, 4, 5);
        tabel.setRowHeight(56);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(64);
        tabel.getColumnModel().getColumn(0).setMaxWidth(80);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(240);
        tabel.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, "", s, false, r, c);
                l.setIcon(new IkonProduk((Produk) v, 44, 44));
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS));
                return l;
            }
        });
        tabel.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                String teks = String.valueOf(v);
                l.setForeground("Tersedia".equals(teks) ? Tema.HIJAU_GELAP
                        : "Habis".equals(teks) ? Tema.BAHAYA : Tema.TEKS_REDUP);
                l.setFont(Tema.font(Font.BOLD, 13));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ubahTerpilih();
                }
            }
        });

        PanelBulat kartu = new PanelBulat(Color.WHITE, 24, 4);
        kartu.setLayout(new BorderLayout(0, 6));
        kartu.setIsi(12);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(null);
        gulir.getViewport().setBackground(Color.WHITE);
        kartu.add(gulir, BorderLayout.CENTER);
        kartu.add(labelJumlah, BorderLayout.SOUTH);
        add(kartu, BorderLayout.CENTER);

        muat();
        pusat.daftar(PusatPerubahan.Topik.MENU, this::muat);
    }

    private void muat() {
        try {
            semua = kontrol.semua();
        } catch (RuntimeException ex) {
            semua = new ArrayList<Produk>();
            Tema.galat(this, ex);
        }
        isiTabel();
    }

    private static String status(Produk p) {
        if (!p.isAktif()) {
            return "Nonaktif";
        }
        return p.isHabis() ? "Habis" : "Tersedia";
    }

    private void isiTabel() {
        String kata = kolomCari.getText().trim().toLowerCase();
        tampil = new ArrayList<Produk>();
        model.setRowCount(0);
        int habis = 0;
        for (Produk p : semua) {
            if (!kata.isEmpty() && !p.getNama().toLowerCase().contains(kata)
                    && !p.getKategori().toLowerCase().contains(kata) && !p.getKode().toLowerCase().contains(kata)) {
                continue;
            }
            tampil.add(p);
            if (p.isAktif() && p.isHabis()) {
                habis++;
            }
            model.addRow(new Object[] {p, p.getKode(), p.getNama(), p.getKategori(),
                Format.rupiah(p.getHarga()), String.valueOf(p.getStok()), status(p)});
        }
        labelJumlah.setText(tampil.size() + " menu" + (habis > 0 ? ", " + habis + " habis" : ""));
    }

    private Produk terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 || baris >= tampil.size() ? null : tampil.get(baris);
    }

    private Produk wajibTerpilih() {
        Produk p = terpilih();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.",
                    "UMMAPOS", JOptionPane.INFORMATION_MESSAGE);
        }
        return p;
    }

    private void ubahTerpilih() {
        Produk p = wajibTerpilih();
        if (p != null) {
            formMenu(p);
        }
    }

    /** Satu formulir untuk tambah (p == null) dan ubah. */
    private void formMenu(final Produk p) {
        final KolomBulat nama = new KolomBulat(null);
        final KolomBulat harga = new KolomBulat(null);
        final KolomBulat stok = new KolomBulat("contoh: 30");
        final JComboBox<String> kategori = new JComboBox<String>(daftarKategori());
        kategori.setEditable(true);

        final byte[][] gambar = {p == null ? null : p.getGambar()};
        final boolean[] berubah = {false};
        final FotoProduk pratinjau = new FotoProduk(96, 96, 16);

        if (p == null) {
            kategori.setSelectedItem("Dimsum");
        } else {
            nama.setText(p.getNama());
            harga.setText(String.valueOf(p.getHarga()));
            stok.setText(String.valueOf(p.getStok()));
            kategori.setSelectedItem(p.getKategori());
            pratinjau.atur(p.getGambar(), Format.inisial(p.getNama()), p.getKategori());
        }

        // baris foto: pratinjau + tombol pilih / hapus
        final JPanel barisFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        barisFoto.setPreferredSize(new Dimension(260, 100));
        JPanel tombolFoto = new JPanel();
        tombolFoto.setLayout(new BoxLayout(tombolFoto, BoxLayout.Y_AXIS));
        TombolBulat pilih = new TombolBulat("Pilih Foto...", TombolBulat.Gaya.SEKUNDER);
        TombolBulat hapus = new TombolBulat("Hapus Foto", TombolBulat.Gaya.OUTLINE);
        pilih.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        hapus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tombolFoto.add(Box.createVerticalStrut(10));
        tombolFoto.add(pilih);
        tombolFoto.add(Box.createVerticalStrut(8));
        tombolFoto.add(hapus);
        barisFoto.add(pratinjau);
        barisFoto.add(tombolFoto);

        pilih.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Pilih foto menu");
            fc.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG, GIF, BMP)",
                    "jpg", "jpeg", "png", "gif", "bmp"));
            if (fc.showOpenDialog(barisFoto) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            try {
                File berkas = fc.getSelectedFile();
                byte[] data = Gambar.dariBerkas(berkas);
                gambar[0] = data;
                berubah[0] = true;
                pratinjau.atur(data, Format.inisial(nama.getText().isEmpty() ? "Foto" : nama.getText()), "");
            } catch (RuntimeException ex) {
                Tema.galat(barisFoto, ex);
            }
        });
        hapus.addActionListener(e -> {
            gambar[0] = null;
            berubah[0] = true;
            pratinjau.atur(null, p == null ? "Foto" : Format.inisial(p.getNama()), p == null ? "" : p.getKategori());
        });

        JPanel form = Tema.formulir(new String[] {"Nama menu", "Kategori", "Harga (Rp)", "Stok (porsi)", "Foto"},
                new JComponent[] {nama, kategori, harga, stok, barisFoto});
        String judul = p == null ? "Tambah Menu" : "Ubah Menu " + p.getKode();
        if (JOptionPane.showConfirmDialog(this, form, judul, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            int h = Format.parseBulat(harga.getText(), "Harga");
            int s = Format.parseBulat(stok.getText(), "Stok");
            String k = String.valueOf(kategori.getEditor().getItem());
            if (p == null) {
                Produk baru = kontrol.tambah(nama.getText(), k, h, s, gambar[0]);
                JOptionPane.showMessageDialog(this, "Menu " + baru.getNama() + " ditambahkan dengan kode "
                        + baru.getKode() + ".", "UMMAPOS", JOptionPane.INFORMATION_MESSAGE);
            } else {
                kontrol.ubah(p.getKode(), nama.getText(), k, h, s);
                if (berubah[0]) {
                    kontrol.setGambar(p.getKode(), gambar[0]);
                }
            }
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    /** Nama kategori dari daftar kategori; bila gagal dibaca, dari menu yang ada. */
    private String[] daftarKategori() {
        try {
            List<String> nama = new ArrayList<String>();
            for (Kategori k : kategoriKontrol.semua()) {
                nama.add(k.getNama());
            }
            return nama.toArray(new String[0]);
        } catch (RuntimeException ex) {
            return kontrol.kategori().toArray(new String[0]);
        }
    }

    private void dialogTambahStok() {
        Produk p = wajibTerpilih();
        if (p == null) {
            return;
        }
        KolomBulat jumlah = new KolomBulat("contoh: 30");
        JPanel form = Tema.formulir(
                new String[] {"Menu", "Stok sekarang", "Tambah (porsi)"},
                new JComponent[] {Tema.label(p.getNama(), Font.BOLD, 13, Tema.TEKS),
                    Tema.label(p.getStok() + " porsi", Font.PLAIN, 13, Tema.TEKS), jumlah});
        if (JOptionPane.showConfirmDialog(this, form, "Tambah Stok", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            kontrol.tambahStok(p.getKode(), Format.parseBulat(jumlah.getText(), "Jumlah"));
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    private void ubahStatus() {
        Produk p = wajibTerpilih();
        if (p == null) {
            return;
        }
        try {
            kontrol.setAktif(p.getKode(), !p.isAktif());
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }
}
