package tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import kontrol.KontrolPromo;
import kontrol.PusatPerubahan;
import model.KlaimPromo;
import model.Pelanggan;
import model.StatusPromo;
import util.Format;

/** Layar 2: Cek Promo dan Klaim. */
public class PanelPromo extends JPanel {

    private final KontrolPromo kontrol;
    private Pelanggan terpilih;

    private final KolomBulat kolomCari = new KolomBulat("Ketik nama / No. HP");
    private final JLabel labelNama = Tema.label("Nama   : -", Font.PLAIN, 14, Tema.TEKS);
    private final JLabel labelHp = Tema.label("No. HP : -", Font.PLAIN, 14, Tema.TEKS);
    private final JLabel labelJumlah = Tema.label("Jumlah struk: -", Font.BOLD, 18, Tema.TEKS);
    private final PapanStruk papan = new PapanStruk();
    private final PanelBulat chipStatus = new PanelBulat(Tema.LATAR_BARIS, 16);
    private final JLabel labelStatus = Tema.label("Status: pilih pelanggan terlebih dahulu", Font.BOLD, 13, Tema.TEKS_REDUP);
    private final TombolBulat tombolKlaim = new TombolBulat("Klaim Dimsum Gratis", TombolBulat.Gaya.UTAMA);
    private final DefaultTableModel modelRiwayat = new DefaultTableModel(new Object[] {"Klaim", "Tanggal", "Hadiah"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    public PanelPromo(KontrolPromo kontrol, PusatPerubahan pusat) {
        this.kontrol = kontrol;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---- judul + pencarian ----
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = Tema.judul("Cek Promo dan Klaim");
        JLabel sub = Tema.subjudul("Petugas mengecek struk dan klaim pelanggan");
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel cari = new JPanel(new BorderLayout(10, 0));
        cari.setOpaque(false);
        cari.setAlignmentX(Component.LEFT_ALIGNMENT);
        cari.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        kolomCari.setPreferredSize(new Dimension(100, 42));
        TombolBulat tombolCari = new TombolBulat("Cari", TombolBulat.Gaya.UTAMA);
        tombolCari.setPreferredSize(new Dimension(90, 42));
        tombolCari.addActionListener(e -> cari());
        kolomCari.addActionListener(e -> cari());
        cari.add(kolomCari, BorderLayout.CENTER);
        cari.add(tombolCari, BorderLayout.EAST);
        atas.add(judul);
        atas.add(sub);
        atas.add(Box.createVerticalStrut(14));
        atas.add(cari);
        add(atas, BorderLayout.NORTH);

        // ---- isi ----
        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);

        PanelBulat kartu = new PanelBulat(Color.WHITE, 24, 4);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setIsi(20);

        JLabel judulData = Tema.label("Data pelanggan", Font.BOLD, 13, Tema.TEKS_REDUP);
        for (JLabel l : new JLabel[] {judulData, labelNama, labelHp, labelJumlah}) {
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        papan.setAlignmentX(Component.LEFT_ALIGNMENT);
        papan.setMaximumSize(new Dimension(520, 40));

        chipStatus.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 7));
        chipStatus.add(labelStatus);
        chipStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        chipStatus.setMaximumSize(new Dimension(420, 36));

        tombolKlaim.setPreferredSize(new Dimension(10, 46));
        tombolKlaim.setMaximumSize(new Dimension(420, 46));
        tombolKlaim.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolKlaim.setEnabled(false);
        tombolKlaim.addActionListener(e -> klaim());
        JLabel catatan = Tema.label("Tombol aktif setelah struk mencapai " + kontrol.getAturan().getSyarat(),
                Font.PLAIN, 12, Tema.TEKS_REDUP);
        catatan.setAlignmentX(Component.LEFT_ALIGNMENT);

        kartu.add(judulData);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(labelNama);
        kartu.add(labelHp);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(labelJumlah);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(papan);
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(chipStatus);
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(tombolKlaim);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(catatan);
        isi.add(kartu, BorderLayout.NORTH);

        PanelBulat riwayat = new PanelBulat(Color.WHITE, 24, 4);
        riwayat.setLayout(new BorderLayout(0, 10));
        riwayat.setIsi(16);
        riwayat.add(Tema.label("Riwayat klaim", Font.BOLD, 14, Tema.TEKS), BorderLayout.NORTH);
        JTable tabel = new JTable(modelRiwayat);
        Tema.gayaTabel(tabel);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(null);
        gulir.getViewport().setBackground(Color.WHITE);
        riwayat.add(gulir, BorderLayout.CENTER);
        isi.add(riwayat, BorderLayout.CENTER);

        add(isi, BorderLayout.CENTER);

        pusat.daftar(PusatPerubahan.Topik.PROMO, this::muatUlang);
    }

    private void cari() {
        String kata = kolomCari.getText().trim();
        if (kata.isEmpty()) {
            return;
        }
        try {
            List<Pelanggan> hasil = kontrol.cari(kata);
            if (hasil.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pelanggan \"" + kata + "\" tidak ditemukan.",
                        "UMMAPOS", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Pelanggan p;
            if (hasil.size() == 1) {
                p = hasil.get(0);
            } else {
                Object o = JOptionPane.showInputDialog(this, "Pilih pelanggan:", "Pelanggan",
                        JOptionPane.QUESTION_MESSAGE, null, hasil.toArray(), hasil.get(0));
                if (o == null) {
                    return;
                }
                p = (Pelanggan) o;
            }
            terpilih = p;
            muatUlang();
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    /** Memuat ulang status pelanggan terpilih (juga dipanggil saat ada transaksi baru atau klaim). */
    private void muatUlang() {
        if (terpilih == null) {
            return;
        }
        try {
            StatusPromo s = kontrol.status(terpilih);
            labelNama.setText("Nama   : " + terpilih.getNama());
            labelHp.setText("No. HP : " + terpilih.getNoHp());
            labelJumlah.setText("Jumlah struk: " + s.getJumlahStruk() + " dari " + s.getSyarat());
            papan.atur(s.getJumlahStruk(), s.getSyarat());
            if (s.isLayak()) {
                chipStatus.setWarna(Tema.HIJAU_MUDA);
                labelStatus.setForeground(Tema.HIJAU_GELAP);
                labelStatus.setText("Status: berhak " + kontrol.getAturan().getHadiah().toLowerCase());
            } else {
                chipStatus.setWarna(Tema.LATAR_BARIS);
                labelStatus.setForeground(Tema.TEKS_REDUP);
                labelStatus.setText("Status: belum berhak (kurang " + (s.getSyarat() - s.getJumlahStruk()) + " struk)");
            }
            tombolKlaim.setEnabled(s.isLayak());
            revalidate();
            repaint();

            modelRiwayat.setRowCount(0);
            List<KlaimPromo> riwayat = kontrol.riwayat(terpilih);
            int n = riwayat.size();
            for (int i = 0; i < n; i++) {
                KlaimPromo k = riwayat.get(i);
                modelRiwayat.addRow(new Object[] {"Klaim ke-" + (n - i), Format.tanggalJam(k.getWaktu()), k.getHadiah()});
            }
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    private void klaim() {
        if (terpilih == null) {
            return;
        }
        int j = JOptionPane.showConfirmDialog(this,
                "Berikan " + kontrol.getAturan().getHadiah().toLowerCase() + " kepada " + terpilih.getNama() + "?\n"
                + kontrol.getAturan().getSyarat() + " struk akan ditandai sudah diklaim.",
                "Konfirmasi klaim", JOptionPane.YES_NO_OPTION);
        if (j != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            kontrol.klaim(terpilih); // memicu muatUlang() lewat PusatPerubahan
            JOptionPane.showMessageDialog(this, "Klaim tercatat. Serahkan "
                    + kontrol.getAturan().getHadiah().toLowerCase() + " kepada pelanggan.",
                    "UMMAPOS", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
            muatUlang();
        }
    }
}
