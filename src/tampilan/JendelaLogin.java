package tampilan;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import kontrol.KontrolLogin;
import model.Pengguna;

public class JendelaLogin extends JFrame {

    private final KontrolLogin kontrol;
    private final Consumer<Pengguna> setelahMasuk;

    private final KolomBulat kolomUser = new KolomBulat("Username");
    private final KolomSandiBulat kolomSandi = new KolomSandiBulat();
    private final JLabel labelGalat = Tema.label(" ", Font.PLAIN, 12, Tema.BAHAYA);
    private final TombolBulat tombolMasuk = new TombolBulat("Masuk", TombolBulat.Gaya.UTAMA);

    public JendelaLogin(KontrolLogin kontrol, Consumer<Pengguna> setelahMasuk) {
        super("UMMAPOS - Masuk");
        this.kontrol = kontrol;
        this.setelahMasuk = setelahMasuk;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (Logo.ikonJendela() != null) {
            setIconImage(Logo.ikonJendela());
        }

        JPanel latar = new JPanel(new GridBagLayout());
        latar.setBackground(Tema.LATAR);

        PanelBulat kartu = new PanelBulat(Color.WHITE, 28, 6);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setIsi(30, 34, 30, 34);
        kartu.setPreferredSize(new Dimension(400, 480));

        Logo logo = new Logo(92);
        JLabel judul = Tema.label("Masuk ke UMMAPOS", Font.BOLD, 22, Tema.TEKS);
        JLabel sub = Tema.label("Cemilan Umma Faqih", Font.PLAIN, 13, Tema.TEKS_REDUP);
        JLabel labelUser = Tema.label("Username", Font.BOLD, 12, Tema.TEKS_REDUP);
        JLabel labelSandi = Tema.label("Kata sandi", Font.BOLD, 12, Tema.TEKS_REDUP);

        for (JLabel l : new JLabel[] {judul, sub, labelUser, labelSandi, labelGalat}) {
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : new Component[] {kolomUser, kolomSandi}) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            ((javax.swing.JComponent) c).setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            ((javax.swing.JComponent) c).setPreferredSize(new Dimension(100, 42));
        }
        tombolMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        tombolMasuk.setPreferredSize(new Dimension(100, 46));

        // logo di tengah kartu; kolom lain tetap rata kiri
        JPanel barisLogo = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        barisLogo.setOpaque(false);
        barisLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisLogo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        barisLogo.add(logo);
        kartu.add(barisLogo);
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(judul);
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(24));
        kartu.add(labelUser);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(kolomUser);
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(labelSandi);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(kolomSandi);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(labelGalat);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(tombolMasuk);

        latar.add(kartu);
        setContentPane(latar);

        tombolMasuk.addActionListener(e -> masuk());
        kolomUser.addActionListener(e -> kolomSandi.requestFocusInWindow());
        kolomSandi.addActionListener(e -> masuk());

        setSize(620, 640);
        setMinimumSize(new Dimension(520, 600));
        setLocationRelativeTo(null);
    }

    private void masuk() {
        try {
            Pengguna p = kontrol.masuk(kolomUser.getText(), new String(kolomSandi.getPassword()));
            labelGalat.setText(" ");
            setelahMasuk.accept(p);
        } catch (IllegalArgumentException ex) {
            labelGalat.setText(ex.getMessage());
            kolomSandi.setText("");
            kolomSandi.requestFocusInWindow();
        } catch (RuntimeException ex) {
            Tema.galat(this, ex);
        }
    }
}
