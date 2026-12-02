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
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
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
import kontrol.PusatPerubahan;
import model.Kategori;
import util.Gambar;

/** Layar Kategori (khusus pemilik): tambah, ubah nama dan ikon, atau hapus kategori menu. */
public class PanelKategori extends JPanel {

    private final KontrolKategori kontrol;
    private List<Kategori> data = new ArrayList<Kategori>();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"Ikon", "Kategori", "Jumlah menu", "Jenis ikon"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel labelJumlah = Tema.label(" ", Font.PLAIN, 12, Tema.TEKS_REDUP);

    public PanelKategori(KontrolKategori kontrol, PusatPerubahan pusat) {
        this.kontrol = kontrol;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---- atas ----
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = Tema.judul("Data Kategori");
        JLabel sub = Tema.subjudul("Kelola kategori menu dan ikonnya. Ikon tampil di kartu kategori layar Transaksi.");
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        TombolBulat hapus = new TombolBulat("Hapus", TombolBulat.Gaya.BAHAYA);
        TombolBulat ubah = new TombolBulat("Ubah", TombolBulat.Gaya.OUTLINE);
        TombolBulat tambah = new TombolBulat("Tambah Kategori", TombolBulat.Gaya.UTAMA);
        hapus.setPreferredSize(new Dimension(90, 42));
        ubah.setPreferredSize(new Dimension(80, 42));
        tambah.setPreferredSize(new Dimension(170, 42));
        hapus.addActionListener(e -> hapusTerpilih());
        ubah.addActionListener(e -> ubahTerpilih());
        tambah.addActionListener(e -> formKategori(null));
        tombol.add(hapus);
        tombol.add(ubah);
        tombol.add(tambah);

        atas.add(judul);
        atas.add(sub);
        atas.add(Box.createVerticalStrut(14));
        atas.add(tombol);
        add(atas, BorderLayout.NORTH);

        // ---- tabel ----
        Tema.gayaTabel(tabel, 2);
        tabel.setRowHeight(58);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(70);
        tabel.getColumnModel().getColumn(0).setMaxWidth(90);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(260);
        tabel.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, "", s, false, r, c);
                l.setIcon(new IkonSwing((Kategori) v, 44));
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS));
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
            data = kontrol.semua();
        } catch (RuntimeException ex) {
            data = new ArrayList<Kategori>();
            Tema.galat(this, ex);
        }
        model.setRowCount(0);
        for (Kategori k : data) {
            String jenis = k.adaGambar() ? "Gambar sendiri"
                    : Kategori.ikonValid(k.getIkon()) ? "Bawaan: " + Kategori.labelIkon(k.getIkon())
                    : "Otomatis (" + Kategori.labelIkon(k.ikonEfektif()) + ")";
            model.addRow(new Object[] {k, k.getNama(), String.valueOf(k.getJumlahMenu()), jenis});
        }
        labelJumlah.setText(data.size() + " kategori");
    }

    private Kategori terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 || baris >= data.size() ? null : data.get(baris);
    }

    private Kategori wajibTerpilih() {
        Kategori k = terpilih();
        if (k == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori di tabel terlebih dahulu.",
                    "UMMAPOS", JOptionPane.INFORMATION_MESSAGE);
        }
        return k;
    }

    private void ubahTerpilih() {
        Kategori k = wajibTerpilih();
        if (k != null) {
            formKategori(k);
        }
    }

    private void hapusTerpilih() {
        Kategori k = wajibTerpilih();
        if (k == null) {
            return;
        }
        if (k.getJumlahMenu() > 0) {
            JOptionPane.showMessageDialog(this, "Kategori \"" + k.getNama() + "\" masih dipakai "
                    + k.getJumlahMenu() + " menu.\nPindahkan menunya ke kategori lain dulu (menu Menu > Ubah).",
                    "UMMAPOS", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus kategori \"" + k.getNama() + "\"?", "Hapus kategori",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            kontrol.hapus(k.getNama());
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    // =====================================================================
    //  FORMULIR TAMBAH / UBAH (dengan pratinjau kartu langsung)
    // =====================================================================
    private void formKategori(final Kategori k) {
        final KolomBulat nama = new KolomBulat("contoh: Minuman");
        final byte[][] gambar = {k == null ? null : k.getGambar()};

        // pilihan ikon bawaan: indeks 0 = otomatis, 1..n = Kategori.IKON
        final String[] pilihanIkon = new String[Kategori.IKON.length + 1];
        pilihanIkon[0] = "Otomatis (sesuai nama)";
        System.arraycopy(Kategori.LABEL, 0, pilihanIkon, 1, Kategori.LABEL.length);
        final JComboBox<String> ikon = new JComboBox<String>(pilihanIkon);
        ikon.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object v, int i, boolean s, boolean f) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, v, i, s, f);
                int idx = 0;
                for (int n = 0; n < pilihanIkon.length; n++) {
                    if (pilihanIkon[n].equals(v)) {
                        idx = n;
                    }
                }
                l.setIcon(new IkonSwing(idx == 0 ? "semua" : Kategori.IKON[idx - 1], 22));
                l.setIconTextGap(10);
                return l;
            }
        });

        final KartuKategori pratinjau = new KartuKategori("", "", null, true, null);
        final Runnable perbarui = () -> {
            int idx = ikon.getSelectedIndex();
            String kode = idx <= 0 ? null : Kategori.IKON[idx - 1];
            String teks = nama.getText().trim().isEmpty() ? "Nama" : nama.getText().trim();
            int jml = k == null ? 0 : k.getJumlahMenu();
            pratinjau.atur(teks, jml + " menu", new Kategori(teks, kode, gambar[0], jml));
        };

        if (k != null) {
            nama.setText(k.getNama());
            for (int i = 0; i < Kategori.IKON.length; i++) {
                if (Kategori.IKON[i].equals(k.getIkon())) {
                    ikon.setSelectedIndex(i + 1);
                }
            }
        }
        nama.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { perbarui.run(); }
            public void removeUpdate(DocumentEvent e) { perbarui.run(); }
            public void changedUpdate(DocumentEvent e) { perbarui.run(); }
        });
        ikon.addActionListener(e -> perbarui.run());

        // gambar sendiri
        final JPanel barisGambar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        TombolBulat pilih = new TombolBulat("Pilih Gambar...", TombolBulat.Gaya.SEKUNDER);
        TombolBulat hapusGambar = new TombolBulat("Hapus Gambar", TombolBulat.Gaya.OUTLINE);
        pilih.setPreferredSize(new Dimension(130, 36));
        hapusGambar.setPreferredSize(new Dimension(120, 36));
        barisGambar.add(pilih);
        barisGambar.add(hapusGambar);
        pilih.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Pilih gambar ikon");
            fc.setFileFilter(new FileNameExtensionFilter("Gambar (PNG, JPG, GIF, BMP)",
                    "png", "jpg", "jpeg", "gif", "bmp"));
            if (fc.showOpenDialog(barisGambar) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            try {
                File berkas = fc.getSelectedFile();
                gambar[0] = Gambar.ikonDariBerkas(berkas);
                perbarui.run();
            } catch (RuntimeException ex) {
                Tema.galat(barisGambar, ex);
            }
        });
        hapusGambar.addActionListener(e -> {
            gambar[0] = null;
            perbarui.run();
        });

        final JPanel barisPratinjau = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisPratinjau.add(pratinjau);
        barisPratinjau.setPreferredSize(new Dimension(280, 96));
        barisGambar.setPreferredSize(new Dimension(280, 40));
        perbarui.run();

        JPanel form = Tema.formulir(
                new String[] {"Nama kategori", "Ikon bawaan", "Gambar sendiri", "Pratinjau"},
                new JComponent[] {nama, ikon, barisGambar, barisPratinjau});
        JLabel catatan = Tema.label("Gambar sendiri menggantikan ikon bawaan. Kosongkan gambar untuk memakai ikon bawaan.",
                Font.PLAIN, 11, Tema.TEKS_REDUP);
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.add(form, BorderLayout.CENTER);
        isi.add(catatan, BorderLayout.SOUTH);

        String judul = k == null ? "Tambah Kategori" : "Ubah Kategori";
        if (JOptionPane.showConfirmDialog(this, isi, judul, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            int idx = ikon.getSelectedIndex();
            String kode = idx <= 0 ? null : Kategori.IKON[idx - 1];
            if (k == null) {
                kontrol.tambah(nama.getText(), kode, gambar[0]);
            } else {
                kontrol.ubah(k.getNama(), nama.getText(), kode, gambar[0]);
            }
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }
}
