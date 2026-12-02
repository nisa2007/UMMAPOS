package tampilan;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.List;
import util.StrukTeks;

/** Mencetak baris struk lewat printer apa pun (thermal 58/80 mm, printer biasa, atau PDF). */
public final class PencetakStruk {

    private static final double MM_KE_POINT = 72.0 / 25.4;
    private static final double TEPI = 4;
    private static final float UKURAN_MAKS = 11f;

    private PencetakStruk() {
    }

    /**
     * Membuka dialog pilih printer lalu mencetak.
     *
     * @throws IllegalStateException bila tidak ada printer atau pencetakan gagal
     */
    public static void cetak(String namaJob, List<String> baris, int lebarMm) {
        int kolom = StrukTeks.kolomUntuk(lebarMm);
        if (PrinterJob.lookupPrintServices().length == 0) {
            throw new IllegalStateException("Tidak ada printer yang terpasang di komputer ini.");
        }
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(namaJob);
        PageFormat format = job.validatePage(buatFormat(job.defaultPage(), lebarMm, baris.size(), kolom));
        job.setPrintable(buatPrintable(baris, kolom), format);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException e) {
                throw new IllegalStateException("Gagal mencetak: " + e.getMessage());
            }
        }
    }

    /** Kertas selebar kertas struk dengan tinggi mengikuti jumlah baris. */
    public static PageFormat buatFormat(PageFormat dasar, int lebarMm, int jumlahBaris, int kolom) {
        double lebar = lebarMm * MM_KE_POINT;
        double ukuran = Math.min(UKURAN_MAKS, (lebar - 2 * TEPI) / (kolom * 0.6));
        double tinggi = Math.max(200, jumlahBaris * ukuran * 1.3 + 2 * TEPI + 24);
        Paper kertas = new Paper();
        kertas.setSize(lebar, tinggi);
        kertas.setImageableArea(TEPI, TEPI, lebar - 2 * TEPI, tinggi - 2 * TEPI);
        dasar.setPaper(kertas);
        dasar.setOrientation(PageFormat.PORTRAIT);
        return dasar;
    }

    public static Printable buatPrintable(final List<String> baris, final int kolom) {
        return new Printable() {
            @Override
            public int print(Graphics g, PageFormat pf, int halaman) {
                Graphics2D g2 = (Graphics2D) g;
                double lebar = pf.getImageableWidth();
                Font font = paskan(g2, lebar, kolom);
                FontMetrics fm = g2.getFontMetrics(font);
                int tinggiBaris = fm.getHeight();
                int perHalaman = Math.max(1, (int) (pf.getImageableHeight() / tinggiBaris));
                int jumlahHalaman = (baris.size() + perHalaman - 1) / perHalaman;
                if (halaman >= jumlahHalaman) {
                    return NO_SUCH_PAGE;
                }
                g2.translate(pf.getImageableX(), pf.getImageableY());
                g2.setFont(font);
                g2.setColor(Color.BLACK);
                int mulai = halaman * perHalaman;
                int akhir = Math.min(baris.size(), mulai + perHalaman);
                for (int i = mulai; i < akhir; i++) {
                    g2.drawString(baris.get(i), 0, (i - mulai) * tinggiBaris + fm.getAscent());
                }
                return PAGE_EXISTS;
            }
        };
    }

    /** Memilih ukuran huruf monospasi terbesar yang membuat satu baris penuh masih muat di lebar kertas. */
    private static Font paskan(Graphics2D g2, double lebar, int kolom) {
        StringBuilder penuh = new StringBuilder();
        for (int i = 0; i < kolom; i++) {
            penuh.append('0');
        }
        float ukuran = (float) Math.min(UKURAN_MAKS, lebar / (kolom * 0.6));
        Font f = new Font(Font.MONOSPACED, Font.PLAIN, 10).deriveFont(ukuran);
        while (ukuran > 5f && g2.getFontMetrics(f).stringWidth(penuh.toString()) > lebar) {
            ukuran -= 0.25f;
            f = f.deriveFont(ukuran);
        }
        return f;
    }
}
