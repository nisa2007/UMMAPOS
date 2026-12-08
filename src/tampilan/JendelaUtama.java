package tampilan;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.JFrame;

public class JendelaUtama extends JFrame {

    public JendelaUtama(RangkaUtama rangka) {
        super("UMMAPOS - Cemilan Umma Faqih");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (Logo.ikonJendela() != null) {
            setIconImage(Logo.ikonJendela());
        }
        setContentPane(rangka);

        // Ukuran mengikuti area layar yang tersedia (di luar taskbar) supaya bagian bawah, termasuk
        // pilihan metode bayar dan tombol Simpan, tidak keluar dari layar pada laptop berlayar pendek.
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(1100, layar.width), Math.min(680, layar.height)));
        setSize(Math.min(1320, layar.width), Math.min(800, layar.height));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH); // aplikasi kasir paling nyaman dalam layar penuh
    }
}
