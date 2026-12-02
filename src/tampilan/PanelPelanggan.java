package tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import kontrol.KontrolPelanggan;
import kontrol.PusatPerubahan;
import model.Pelanggan;
import model.RingkasanPelanggan;

/** Layar Pelanggan: daftar, cari, tambah, ubah, dan jumlah struk tiap pelanggan. */
public class PanelPelanggan extends JPanel {

    private final KontrolPelanggan kontrol;
    private List<RingkasanPelanggan> data = new ArrayList<RingkasanPelanggan>();

    private final KolomBulat kolomCari = new KolomBulat("Cari nama atau No. HP pelanggan");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"Nama", "No. HP", "Struk", "Status promo", "Sudah klaim"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel labelJumlah = Tema.label(" ", Font.PLAIN, 12, Tema.TEKS_REDUP);

    public PanelPelanggan(KontrolPelanggan kontrol, PusatPerubahan pusat) {
        this.kontrol = kontrol;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---- atas ----
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = Tema.judul("Data Pelanggan");
        JLabel sub = Tema.subjudul("Cari pelanggan yang sudah terdaftar untuk melihat struk yang terkumpul");
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        kolomCari.setPreferredSize(new Dimension(100, 42));
        kolomCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { muat(); }
            public void removeUpdate(DocumentEvent e) { muat(); }
            public void changedUpdate(DocumentEvent e) { muat(); }
        });
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        TombolBulat ubah = new TombolBulat("Ubah", TombolBulat.Gaya.OUTLINE);
        TombolBulat tambah = new TombolBulat("Tambah Pelanggan", TombolBulat.Gaya.UTAMA);
        ubah.setPreferredSize(new Dimension(80, 42));
        tambah.setPreferredSize(new Dimension(170, 42));
        ubah.addActionListener(e -> ubahTerpilih());
        tambah.addActionListener(e -> tambahBaru());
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
        Tema.gayaTabel(tabel, 2, 4);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(240);
        tabel.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                boolean berhak = String.valueOf(v).startsWith("Berhak");
                l.setForeground(berhak ? Tema.HIJAU_GELAP : Tema.TEKS_REDUP);
                l.setFont(Tema.font(berhak ? Font.BOLD : Font.PLAIN, 13));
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
        // struk berubah saat ada transaksi/klaim; pelanggan berubah saat ditambah atau diubah
        pusat.daftar(PusatPerubahan.Topik.PELANGGAN, this::muat);
        pusat.daftar(PusatPerubahan.Topik.PROMO, this::muat);
    }

    private void muat() {
        try {
            data = kontrol.daftar(kolomCari.getText());
        } catch (RuntimeException ex) {
            data = new ArrayList<RingkasanPelanggan>();
            Tema.galat(this, ex);
        }
        int syarat = kontrol.getAturan().getSyarat();
        model.setRowCount(0);
        for (RingkasanPelanggan r : data) {
            boolean berhak = kontrol.getAturan().layak(r.getStrukAktif());
            model.addRow(new Object[] {
                r.getPelanggan().getNama(),
                r.getPelanggan().getNoHp(),
                r.getStrukAktif() + " / " + syarat,
                berhak ? "Berhak " + kontrol.getAturan().getHadiah().toLowerCase()
                        : "Kurang " + (syarat - r.getStrukAktif()) + " struk",
                r.getJumlahKlaim() + "x"});
        }
        labelJumlah.setText(data.size() + " pelanggan");
    }

    private RingkasanPelanggan terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 || baris >= data.size() ? null : data.get(baris);
    }

    private void tambahBaru() {
        KolomBulat nama = new KolomBulat("Nama pelanggan");
        KolomBulat hp = new KolomBulat("08xxxxxxxxxx");
        JPanel form = Tema.formulir(new String[] {"Nama", "No. HP"}, new JComponent[] {nama, hp});
        if (JOptionPane.showConfirmDialog(this, form, "Tambah Pelanggan", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Pelanggan p = kontrol.tambah(nama.getText(), hp.getText());
            kolomCari.setText(p.getNoHp()); // langsung tampilkan pelanggan yang baru didaftarkan
            JOptionPane.showMessageDialog(this, p.getNama() + " berhasil didaftarkan.",
                    "UMMAPOS", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    private void ubahTerpilih() {
        RingkasanPelanggan r = terpilih();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan di tabel terlebih dahulu.",
                    "UMMAPOS", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        KolomBulat nama = new KolomBulat(null);
        KolomBulat hp = new KolomBulat(null);
        nama.setText(r.getPelanggan().getNama());
        hp.setText(r.getPelanggan().getNoHp());
        JPanel form = Tema.formulir(new String[] {"Nama", "No. HP"}, new JComponent[] {nama, hp});
        if (JOptionPane.showConfirmDialog(this, form, "Ubah Pelanggan", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            kontrol.ubah(r.getPelanggan().getId(), nama.getText(), hp.getText());
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }
}
