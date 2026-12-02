import aturan.AturanPromo;
import basisdata.DAOFactory;
import basisdata.KoneksiDB;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import kontrol.KontrolKategori;
import kontrol.KontrolLaporan;
import kontrol.KontrolLogin;
import kontrol.KontrolPelanggan;
import kontrol.KontrolProduk;
import kontrol.KontrolPromo;
import kontrol.KontrolPromoHarian;
import kontrol.KontrolStok;
import kontrol.KontrolTransaksi;
import kontrol.PusatPerubahan;
import model.Pengguna;
import tampilan.JendelaLogin;
import tampilan.JendelaUtama;
import tampilan.RangkaUtama;
import tampilan.Tema;

// Peluncur UMMAPOS: Aplikasi Point of Sale dan Promo Loyalitas Cemilan Umma Faqih.
public class AplikasiUmmaPOS {

    public static void main(String[] args) {
        // Pengaturan koneksi dibaca dari config.properties (lihat config.properties.contoh).
        // Tanpa berkas itu dipakai: root, sandi kosong, database ummapos di localhost:3306.
        // seluruh component dibuat di Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            Tema.pasang();
            mulai();
        });
    }

    private static void mulai() {
        if (!KoneksiDB.getInstance().ujiKoneksi()) {
            Object[] pilihan = {"Coba lagi", "Keluar"};
            int j = JOptionPane.showOptionDialog(null,
                    "Tidak dapat terhubung ke MySQL.\nPeriksa bahwa MySQL menyala, skrip sql/ummapos.sql\n"
                    + "sudah dijalankan, pustaka MySQL Connector/J sudah ditambahkan,\n"
                    + "dan config.properties berisi pengguna serta sandi yang benar.",
                    "UMMAPOS", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, pilihan, pilihan[0]);
            if (j == 0) {
                mulai();
            } else {
                System.exit(0);
            }
            return;
        }
        KontrolLogin kontrolLogin = new KontrolLogin(DAOFactory.buatPenggunaDAO());
        JendelaLogin[] login = new JendelaLogin[1];
        login[0] = new JendelaLogin(kontrolLogin, pengguna -> {
            login[0].dispose();
            bukaUtama(pengguna);
        });
        login[0].setVisible(true);
    }

    private static void bukaUtama(Pengguna pengguna) {
        PusatPerubahan pusat = new PusatPerubahan();
        KontrolPromoHarian promoHarian = new KontrolPromoHarian(DAOFactory.buatPromoHarianDAO(), pusat);
        KontrolTransaksi transaksi = new KontrolTransaksi(pengguna, DAOFactory.buatProdukDAO(),
                DAOFactory.buatPelangganDAO(), DAOFactory.buatTransaksiDAO(), promoHarian, pusat);
        KontrolPromo promo = new KontrolPromo(DAOFactory.buatPromoDAO(), DAOFactory.buatPelangganDAO(),
                pengguna, AturanPromo.standar(), pusat);
        KontrolPelanggan pelanggan = new KontrolPelanggan(DAOFactory.buatPelangganDAO(), AturanPromo.standar(), pusat);
        KontrolProduk produk = new KontrolProduk(DAOFactory.buatProdukDAO(), pusat);
        KontrolKategori kategori = new KontrolKategori(DAOFactory.buatKategoriDAO(), pusat);
        KontrolStok stok = new KontrolStok(DAOFactory.buatBahanDAO(), pusat);
        KontrolLaporan laporan = new KontrolLaporan(DAOFactory.buatLaporanDAO());
        RangkaUtama rangka = new RangkaUtama(pengguna, transaksi, promo, pelanggan, produk, kategori, promoHarian, stok, laporan, pusat,
                AplikasiUmmaPOS::mulai);
        new JendelaUtama(rangka).setVisible(true);
    }
}
