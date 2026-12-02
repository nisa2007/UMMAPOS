package tampilan;

import java.awt.Dimension;
import javax.swing.JFrame;

public class JendelaUtama extends JFrame {

    public JendelaUtama(RangkaUtama rangka) {
        super("UMMAPOS - Cemilan Umma Faqih");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (Logo.ikonJendela() != null) {
            setIconImage(Logo.ikonJendela());
        }
        setContentPane(rangka);
        setMinimumSize(new Dimension(1100, 680));
        setSize(1320, 800);
        setLocationRelativeTo(null);
    }
}
