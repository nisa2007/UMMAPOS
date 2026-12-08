package tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.print.PrinterException;
import java.io.File;
import java.time.LocalDate;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import kontrol.KontrolLaporan;
import kontrol.PusatPerubahan;
import model.MetodeBayar;
import model.RingkasanLaporan;
import util.Format;

/** Layar 4: Laporan Penjualan (khusus pemilik). */
public class PanelLaporan extends JPanel {

    private final KontrolLaporan kontrol;
    private final KolomBulat kolomDari = new KolomBulat("dd/mm/yyyy");
    private final KolomBulat kolomSampai = new KolomBulat("dd/mm/yyyy");
    private final JLabel nilaiPenjualan = Tema.label("-", Font.BOLD, 22, Tema.HIJAU_GELAP);
    private final JLabel nilaiTransaksi = Tema.label("-", Font.BOLD, 22, Tema.TEKS);
    private final JLabel nilaiKlaim = Tema.label("-", Font.BOLD, 22, Tema.TEKS);
    private final JLabel nilaiDiskon = Tema.label("-", Font.BOLD, 22, Tema.TEKS);
    private final JLabel nilaiTunai = Tema.label("-", Font.BOLD, 18, Tema.TEKS);
    private final JLabel nilaiQris = Tema.label("-", Font.BOLD, 18, Tema.TEKS);
    private final JLabel nilaiTransfer = Tema.label("-", Font.BOLD, 18, Tema.TEKS);
    private final GrafikBatang grafik = new GrafikBatang();
    private boolean sudahTampil;

    public PanelLaporan(KontrolLaporan kontrol, PusatPerubahan pusat) {
        this.kontrol = kontrol;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        LocalDate hariIni = LocalDate.now();
        kolomDari.setText(Format.tanggal(hariIni.withDayOfMonth(1)));
        kolomSampai.setText(Format.tanggal(hariIni));

        // ---- atas: judul + filter ----
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = Tema.judul("Laporan Penjualan");
        JLabel sub = Tema.subjudul("Pemilik melihat laporan");
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filter.setOpaque(false);
        filter.setAlignmentX(Component.LEFT_ALIGNMENT);
        kolomDari.setPreferredSize(new Dimension(150, 42));
        kolomSampai.setPreferredSize(new Dimension(150, 42));
        TombolBulat tampil = new TombolBulat("Tampilkan", TombolBulat.Gaya.UTAMA);
        tampil.setPreferredSize(new Dimension(120, 42));
        tampil.addActionListener(e -> tampilkan(true));
        filter.add(Tema.label("Dari tanggal", Font.BOLD, 13, Tema.TEKS_REDUP));
        filter.add(kolomDari);
        filter.add(Tema.label("Sampai tanggal", Font.BOLD, 13, Tema.TEKS_REDUP));
        filter.add(kolomSampai);
        filter.add(tampil);

        atas.add(judul);
        atas.add(sub);
        atas.add(Box.createVerticalStrut(12));
        atas.add(filter);
        add(atas, BorderLayout.NORTH);

        // ---- tengah ----
        JPanel tengah = new JPanel(new BorderLayout(0, 16));
        tengah.setOpaque(false);

        JPanel statistik = new JPanel(new GridLayout(1, 4, 16, 0));
        statistik.setOpaque(false);
        statistik.add(kartuStat("Penjualan Bersih", nilaiPenjualan));
        statistik.add(kartuStat("Transaksi", nilaiTransaksi));
        statistik.add(kartuStat("Potongan Promo Harian", nilaiDiskon));
        statistik.add(kartuStat("Promo Struk Diklaim", nilaiKlaim));
        JPanel metode = new JPanel(new GridLayout(1, 3, 16, 0));
        metode.setOpaque(false);
        metode.add(kartuStat("Diterima via Tunai", nilaiTunai));
        metode.add(kartuStat("Diterima via QRIS", nilaiQris));
        metode.add(kartuStat("Diterima via Transfer", nilaiTransfer));
        JPanel kepala = new JPanel();
        kepala.setOpaque(false);
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.Y_AXIS));
        statistik.setAlignmentX(Component.LEFT_ALIGNMENT);
        metode.setAlignmentX(Component.LEFT_ALIGNMENT);
        kepala.add(statistik);
        kepala.add(Box.createVerticalStrut(12));
        kepala.add(metode);
        tengah.add(kepala, BorderLayout.NORTH);

        PanelBulat kartuGrafik = new PanelBulat(Color.WHITE, 24, 4);
        kartuGrafik.setLayout(new BorderLayout(0, 10));
        kartuGrafik.setIsi(18);
        kartuGrafik.add(Tema.label("Produk terlaris", Font.BOLD, 15, Tema.TEKS), BorderLayout.NORTH);
        JScrollPane gulir = new JScrollPane(grafik);
        gulir.setBorder(null);
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        kartuGrafik.add(gulir, BorderLayout.CENTER);
        tengah.add(kartuGrafik, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        // ---- bawah ----
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bawah.setOpaque(false);
        TombolBulat cetak = new TombolBulat("Cetak", TombolBulat.Gaya.OUTLINE);
        TombolBulat unduh = new TombolBulat("Unduh CSV", TombolBulat.Gaya.UTAMA);
        cetak.addActionListener(e -> cetak());
        unduh.addActionListener(e -> unduh());
        bawah.add(cetak);
        bawah.add(unduh);
        add(bawah, BorderLayout.SOUTH);

        tampilkan(false);
        Runnable segarkan = () -> {
            if (sudahTampil) {
                tampilkan(false);
            }
        };
        pusat.daftar(PusatPerubahan.Topik.TRANSAKSI, segarkan);
        pusat.daftar(PusatPerubahan.Topik.PROMO, segarkan);
    }

    private JPanel kartuStat(String judul, JLabel nilai) {
        PanelBulat k = new PanelBulat(Color.WHITE, 22, 4);
        k.setLayout(new BoxLayout(k, BoxLayout.Y_AXIS));
        k.setIsi(16);
        JLabel j = Tema.label(judul, Font.PLAIN, 13, Tema.TEKS_REDUP);
        j.setAlignmentX(Component.LEFT_ALIGNMENT);
        nilai.setAlignmentX(Component.LEFT_ALIGNMENT);
        k.add(j);
        k.add(Box.createVerticalStrut(6));
        k.add(nilai);
        return k;
    }

    private LocalDate[] periode() {
        LocalDate dari = Format.parseTanggal(kolomDari.getText());
        LocalDate sampai = Format.parseTanggal(kolomSampai.getText());
        return new LocalDate[] {dari, sampai};
    }

    private void tampilkan(boolean tampilGalat) {
        try {
            LocalDate[] p = periode();
            RingkasanLaporan r = kontrol.ringkasan(p[0], p[1]);
            nilaiPenjualan.setText(Format.rupiah(r.getTotalPenjualan()));
            nilaiTransaksi.setText(String.valueOf(r.getJumlahTransaksi()));
            nilaiKlaim.setText(String.valueOf(r.getPromoDiklaim()));
            nilaiDiskon.setText(Format.rupiah(r.getTotalDiskon()));
            nilaiTunai.setText(Format.rupiah(r.totalMetode(MetodeBayar.TUNAI)));
            nilaiQris.setText(Format.rupiah(r.totalMetode(MetodeBayar.QRIS)));
            nilaiTransfer.setText(Format.rupiah(r.totalMetode(MetodeBayar.TRANSFER)));
            grafik.atur(kontrol.terlaris(p[0], p[1]));
            sudahTampil = true;
        } catch (RuntimeException ex) {
            if (tampilGalat) {
                Tema.galat(this, ex);
            }
        }
    }

    private void cetak() {
        try {
            LocalDate[] p = periode();
            JTextArea area = new JTextArea(kontrol.teksLaporan(p[0], p[1]));
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            area.print();
        } catch (PrinterException ex) {
            Tema.galat(this, new IllegalStateException("Gagal mencetak: " + ex.getMessage()));
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }

    private void unduh() {
        try {
            LocalDate[] p = periode();
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("laporan_penjualan.csv"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            kontrol.eksporCsv(fc.getSelectedFile(), p[0], p[1]);
            JOptionPane.showMessageDialog(this, "Laporan tersimpan di:\n" + fc.getSelectedFile().getAbsolutePath(),
                    "UMMAPOS", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }
}
