package tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import kontrol.KontrolProduk;
import kontrol.KontrolPromoHarian;
import kontrol.PusatPerubahan;
import model.Produk;
import model.PromoHarian;
import util.Format;

/** Layar Promo Harian (khusus pemilik): diskon persen atau potongan rupiah pada hari tertentu. */
public class PanelPromoHarian extends JPanel {

    /** Pilihan kategori atau menu di formulir: nilai disimpan, label ditampilkan. */
    private static final class Opsi {
        final String nilai;
        final String label;

        Opsi(String nilai, String label) {
            this.nilai = nilai;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final String[] SINGKAT_HARI = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    private final KontrolPromoHarian kontrol;
    private final KontrolProduk produk;
    private List<PromoHarian> data = new ArrayList<PromoHarian>();
    private Map<String, String> namaMenu = new HashMap<String, String>();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"Promo", "Aturan", "Hari", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel labelJumlah = Tema.label(" ", Font.PLAIN, 12, Tema.TEKS_REDUP);

    public PanelPromoHarian(KontrolPromoHarian kontrol, KontrolProduk produk, PusatPerubahan pusat) {
        this.kontrol = kontrol;
        this.produk = produk;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---- atas ----
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = Tema.judul("Promo Harian");
        JLabel sub = Tema.subjudul("Potongan otomatis di layar Transaksi pada hari yang dipilih. "
                + "Bila beberapa promo cocok, dipakai satu yang paling menguntungkan pelanggan.");
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        TombolBulat hapus = new TombolBulat("Hapus", TombolBulat.Gaya.BAHAYA);
        TombolBulat status = new TombolBulat("Aktif / Nonaktif", TombolBulat.Gaya.OUTLINE);
        TombolBulat ubah = new TombolBulat("Ubah", TombolBulat.Gaya.OUTLINE);
        TombolBulat tambah = new TombolBulat("Tambah Promo", TombolBulat.Gaya.UTAMA);
        hapus.setPreferredSize(new Dimension(90, 42));
        status.setPreferredSize(new Dimension(150, 42));
        ubah.setPreferredSize(new Dimension(80, 42));
        tambah.setPreferredSize(new Dimension(150, 42));
        hapus.addActionListener(e -> hapusTerpilih());
        status.addActionListener(e -> ubahStatus());
        ubah.addActionListener(e -> ubahTerpilih());
        tambah.addActionListener(e -> formPromo(null));
        tombol.add(hapus);
        tombol.add(status);
        tombol.add(ubah);
        tombol.add(tambah);

        atas.add(judul);
        atas.add(sub);
        atas.add(Box.createVerticalStrut(14));
        atas.add(tombol);
        add(atas, BorderLayout.NORTH);

        // ---- tabel ----
        Tema.gayaTabel(tabel);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(200);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(340);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                String teks = String.valueOf(v);
                l.setForeground(teks.startsWith("Berlaku") ? Tema.HIJAU_GELAP
                        : "Nonaktif".equals(teks) ? Tema.BAHAYA : Tema.TEKS_REDUP);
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
        pusat.daftar(PusatPerubahan.Topik.PROMO_HARIAN, this::muat);
        pusat.daftar(PusatPerubahan.Topik.MENU, this::muat);
    }

    private void muat() {
        try {
            data = kontrol.semua();
            namaMenu = new HashMap<String, String>();
            for (Produk p : produk.semua()) {
                namaMenu.put(p.getKode(), p.getNama());
            }
        } catch (RuntimeException ex) {
            data = new ArrayList<PromoHarian>();
            Tema.galat(this, ex);
        }
        DayOfWeek hariIni = LocalDate.now().getDayOfWeek();
        model.setRowCount(0);
        int berlaku = 0;
        for (PromoHarian p : data) {
            String status;
            if (!p.isAktif()) {
                status = "Nonaktif";
            } else if (p.berlakuPada(hariIni)) {
                status = "Berlaku hari ini";
                berlaku++;
            } else {
                status = "Aktif";
            }
            model.addRow(new Object[] {p.getNama(), p.ringkas(namaMenu), p.hariTeks(), status});
        }
        labelJumlah.setText(data.size() + " promo" + (berlaku > 0 ? ", " + berlaku + " berlaku hari ini" : "")
                + "  |  Hari ini: " + PromoHarian.namaHari(hariIni));
    }

    private PromoHarian terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 || baris >= data.size() ? null : data.get(baris);
    }

    private PromoHarian wajibTerpilih() {
        PromoHarian p = terpilih();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Pilih promo di tabel terlebih dahulu.",
                    "UMMAPOS", JOptionPane.INFORMATION_MESSAGE);
        }
        return p;
    }

    private void ubahTerpilih() {
        PromoHarian p = wajibTerpilih();
        if (p != null) {
            formPromo(p);
        }
    }

    private void ubahStatus() {
        PromoHarian p = wajibTerpilih();
        if (p == null) {
            return;
        }
        try {
            kontrol.setAktif(p.getId(), !p.isAktif());
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    private void hapusTerpilih() {
        PromoHarian p = wajibTerpilih();
        if (p == null) {
            return;
        }
        int j = JOptionPane.showConfirmDialog(this,
                "Hapus promo \"" + p.getNama() + "\"?\nTransaksi yang sudah tercatat tidak terpengaruh.",
                "Hapus promo", JOptionPane.YES_NO_OPTION);
        if (j != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            kontrol.hapus(p.getId());
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    // =====================================================================
    //  FORMULIR TAMBAH / UBAH
    // =====================================================================
    private void formPromo(final PromoHarian p) {
        final KolomBulat nama = new KolomBulat("contoh: Promo Jumat Berkah");
        final KolomBulat nilai = new KolomBulat(null);
        final KolomBulat minimal = new KolomBulat("kosong = tanpa minimal belanja");
        final JComboBox<String> jenis = new JComboBox<String>(new String[] {
            "Diskon persen (%)", "Potongan rupiah dari total belanja (Rp)"});
        final JComboBox<String> target = new JComboBox<String>(new String[] {
            "Semua menu", "Kategori tertentu", "Menu tertentu"});
        final JComboBox<Opsi> pilihan = new JComboBox<Opsi>();

        // daftar kategori dan menu untuk pilihan target
        final List<Opsi> kategori = new ArrayList<Opsi>();
        final List<Opsi> menu = new ArrayList<Opsi>();
        try {
            for (String k : new TreeSet<String>(produk.kategori())) {
                kategori.add(new Opsi(k, k));
            }
            for (Produk pr : produk.semua()) {
                menu.add(new Opsi(pr.getKode(), pr.getNama() + " (" + pr.getKode() + ")"));
            }
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
            return;
        }

        // hari berlaku
        final JCheckBox[] hari = new JCheckBox[7];
        JPanel barisHari = new JPanel(new GridLayout(2, 4, 4, 0));
        for (int i = 0; i < 7; i++) {
            hari[i] = new JCheckBox(SINGKAT_HARI[i]);
            hari[i].setFont(Tema.font(Font.PLAIN, 13));
            barisHari.add(hari[i]);
        }
        barisHari.setPreferredSize(new Dimension(280, 56));

        final Runnable sesuaikan = () -> {
            boolean persen = jenis.getSelectedIndex() == 0;
            nilai.setPetunjuk(persen ? "contoh: 10 (artinya 10%)" : "contoh: 5000 (artinya Rp 5.000)");
            target.setEnabled(persen);
            int t = persen ? target.getSelectedIndex() : 0;
            pilihan.setEnabled(persen && t > 0);
            pilihan.removeAllItems();
            if (persen && t > 0) {
                for (Opsi o : t == 1 ? kategori : menu) {
                    pilihan.addItem(o);
                }
            }
        };

        // isi awal
        if (p == null) {
            hari[4].setSelected(true); // Jumat sebagai contoh awal
        } else {
            nama.setText(p.getNama());
            jenis.setSelectedIndex(p.getJenis() == PromoHarian.Jenis.PERSEN ? 0 : 1);
            nilai.setText(String.valueOf(p.getNilai()));
            minimal.setText(p.getMinBelanja() > 0 ? String.valueOf(p.getMinBelanja()) : "");
            target.setSelectedIndex(p.getTarget().ordinal());
            for (int i = 0; i < 7; i++) {
                hari[i].setSelected(p.getHari().contains(DayOfWeek.of(i + 1)));
            }
        }
        sesuaikan.run();
        if (p != null && p.getTarget() != PromoHarian.Target.SEMUA) {
            for (int i = 0; i < pilihan.getItemCount(); i++) {
                if (pilihan.getItemAt(i).nilai.equals(p.getTargetNilai())) {
                    pilihan.setSelectedIndex(i);
                }
            }
        }
        jenis.addActionListener(e -> sesuaikan.run());
        target.addActionListener(e -> sesuaikan.run());

        JPanel form = Tema.formulir(
                new String[] {"Nama promo", "Jenis", "Besar potongan", "Minimal belanja (Rp)",
                    "Berlaku untuk", "Pilihan", "Hari berlaku"},
                new JComponent[] {nama, jenis, nilai, minimal, target, pilihan, barisHari});
        String judul = p == null ? "Tambah Promo Harian" : "Ubah Promo Harian";
        if (JOptionPane.showConfirmDialog(this, form, judul, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            PromoHarian.Jenis j = jenis.getSelectedIndex() == 0 ? PromoHarian.Jenis.PERSEN : PromoHarian.Jenis.RUPIAH;
            PromoHarian.Target tg = j == PromoHarian.Jenis.RUPIAH
                    ? PromoHarian.Target.SEMUA : PromoHarian.Target.values()[target.getSelectedIndex()];
            String tn = null;
            if (tg != PromoHarian.Target.SEMUA) {
                Opsi o = (Opsi) pilihan.getSelectedItem();
                tn = o == null ? null : o.nilai;
            }
            Set<DayOfWeek> hs = EnumSet.noneOf(DayOfWeek.class);
            for (int i = 0; i < 7; i++) {
                if (hari[i].isSelected()) {
                    hs.add(DayOfWeek.of(i + 1));
                }
            }
            PromoHarian baru = new PromoHarian(p == null ? 0 : p.getId(), nama.getText(), j,
                    Format.parseBulat(nilai.getText(), "Besar potongan"),
                    Format.parseBulat(minimal.getText(), "Minimal belanja"), tg, tn, hs, p == null || p.isAktif());
            if (p == null) {
                kontrol.tambah(baru);
            } else {
                kontrol.ubah(baru);
            }
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }
}
