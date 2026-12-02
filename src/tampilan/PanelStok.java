package tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import kontrol.KontrolStok;
import kontrol.PusatPerubahan;
import model.BahanBaku;
import model.Pengguna;
import util.Format;

/** Layar 3: Data Stok Bahan. */
public class PanelStok extends JPanel {

    private final KontrolStok kontrol;
    private final Pengguna pengguna;
    private List<BahanBaku> data = new ArrayList<BahanBaku>();

    private final KolomBulat kolomCari = new KolomBulat("Cari bahan baku");
    private final DefaultTableModel model = new DefaultTableModel(new Object[] {"Bahan", "Stok", "Min", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JTextArea areaBelanja = new JTextArea();

    public PanelStok(KontrolStok kontrol, Pengguna pengguna, PusatPerubahan pusat) {
        this.kontrol = kontrol;
        this.pengguna = pengguna;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---- atas ----
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = Tema.judul("Data Stok Bahan");
        JLabel sub = Tema.subjudul("Petugas dan pemilik memantau stok. Menipis bila stok kurang dari minimum.");
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        kolomCari.setAlignmentX(Component.LEFT_ALIGNMENT);
        kolomCari.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        kolomCari.setPreferredSize(new Dimension(100, 42));
        kolomCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { isiTabel(); }
            public void removeUpdate(DocumentEvent e) { isiTabel(); }
            public void changedUpdate(DocumentEvent e) { isiTabel(); }
        });
        atas.add(judul);
        atas.add(sub);
        atas.add(Box.createVerticalStrut(14));
        atas.add(kolomCari);
        add(atas, BorderLayout.NORTH);

        // ---- tabel ----
        Tema.gayaTabel(tabel, 1, 2);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(260);
        tabel.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                boolean menipis = "Menipis".equals(v);
                l.setForeground(menipis ? Tema.BAHAYA : Tema.HIJAU_GELAP);
                l.setFont(Tema.font(Font.BOLD, 13));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });
        PanelBulat kartuTabel = new PanelBulat(Color.WHITE, 24, 4);
        kartuTabel.setLayout(new BorderLayout());
        kartuTabel.setIsi(12);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(null);
        gulir.getViewport().setBackground(Color.WHITE);
        kartuTabel.add(gulir, BorderLayout.CENTER);
        add(kartuTabel, BorderLayout.CENTER);

        // ---- bawah: daftar belanja + tombol ----
        PanelBulat bawah = new PanelBulat(Color.WHITE, 24, 4);
        bawah.setLayout(new BorderLayout(0, 10));
        bawah.setIsi(16);
        bawah.add(Tema.label("Daftar belanja (stok menipis)", Font.BOLD, 14, Tema.TEKS), BorderLayout.NORTH);
        areaBelanja.setEditable(false);
        areaBelanja.setOpaque(false);
        areaBelanja.setFocusable(false);
        areaBelanja.setFont(Tema.font(Font.PLAIN, 13));
        areaBelanja.setRows(3);
        bawah.add(areaBelanja, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        TombolBulat masuk = new TombolBulat("Bahan Masuk", TombolBulat.Gaya.UTAMA);
        TombolBulat keluar = new TombolBulat("Pemakaian Bahan", TombolBulat.Gaya.OUTLINE);
        masuk.addActionListener(e -> dialogMasuk());
        keluar.addActionListener(e -> dialogKeluar());
        tombol.add(keluar);
        tombol.add(masuk);
        bawah.add(tombol, BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        muat();
        pusat.daftar(PusatPerubahan.Topik.STOK, this::muat);
    }

    private void muat() {
        try {
            data = kontrol.daftar();
        } catch (RuntimeException ex) {
            data = new ArrayList<BahanBaku>();
            Tema.galat(this, ex);
        }
        isiTabel();
        isiBelanja();
    }

    private void isiTabel() {
        model.setRowCount(0);
        String kata = kolomCari.getText().trim().toLowerCase();
        for (BahanBaku b : data) {
            if (!kata.isEmpty() && !b.getNama().toLowerCase().contains(kata)) {
                continue;
            }
            model.addRow(new Object[] {b.toString(), Format.angka(b.getStok()), Format.angka(b.getStokMinimum()),
                b.isMenipis() ? "Menipis" : "Aman"});
        }
    }

    private void isiBelanja() {
        StringBuilder sb = new StringBuilder();
        int no = 1;
        for (BahanBaku b : data) {
            if (b.isMenipis()) {
                sb.append(no++).append(". ").append(b.getNama()).append("  (stok ").append(Format.angka(b.getStok()))
                        .append(" ").append(b.getSatuan()).append(", minimum ").append(Format.angka(b.getStokMinimum()))
                        .append(")\n");
            }
        }
        areaBelanja.setText(no == 1 ? "Semua stok aman." : sb.toString().trim());
    }

    // ---------- dialog ----------
    private void dialogMasuk() {
        if (data.isEmpty()) {
            return;
        }
        JComboBox<BahanBaku> pilih = new JComboBox<BahanBaku>(data.toArray(new BahanBaku[0]));
        KolomBulat jumlah = new KolomBulat("contoh: 10");
        KolomBulat harga = new KolomBulat("Total harga beli, boleh kosong");
        JPanel form = Tema.formulir(new String[] {"Bahan", "Jumlah", "Total harga (Rp)"},
                new JComponent[] {pilih, jumlah, harga});
        if (JOptionPane.showConfirmDialog(this, form, "Bahan Masuk", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            BahanBaku b = (BahanBaku) pilih.getSelectedItem();
            kontrol.masuk(pengguna.getId(), b.getKode(), Format.parseDesimal(jumlah.getText()),
                    Format.parseBulat(harga.getText(), "Harga"));
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    private void dialogKeluar() {
        if (data.isEmpty()) {
            return;
        }
        JComboBox<BahanBaku> pilih = new JComboBox<BahanBaku>(data.toArray(new BahanBaku[0]));
        KolomBulat jumlah = new KolomBulat("contoh: 2");
        JPanel form = Tema.formulir(new String[] {"Bahan", "Jumlah dipakai"}, new JComponent[] {pilih, jumlah});
        if (JOptionPane.showConfirmDialog(this, form, "Pemakaian Bahan", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            BahanBaku b = (BahanBaku) pilih.getSelectedItem();
            BigDecimal n = Format.parseDesimal(jumlah.getText());
            kontrol.keluar(pengguna.getId(), b.getKode(), n);
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }
}
