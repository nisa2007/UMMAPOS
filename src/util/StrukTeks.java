package util;

import java.util.ArrayList;
import java.util.List;
import model.ItemKeranjang;
import model.MetodeBayar;
import model.Pelanggan;
import model.StatusPromo;
import model.Transaksi;

/** Menyusun isi struk sebagai baris teks berlebar tetap (cocok untuk printer struk thermal). */
public final class StrukTeks {

    private StrukTeks() {
    }

    /** Jumlah karakter per baris menurut lebar kertas. */
    public static int kolomUntuk(int lebarMm) {
        if (lebarMm <= 58) {
            return 32;
        }
        if (lebarMm <= 80) {
            return 42;
        }
        return 60;
    }

    public static List<String> susun(Transaksi t, String kasir, Pelanggan pelanggan, StatusPromo status, int kolom) {
        List<String> b = new ArrayList<String>();
        String garis = ulang('-', kolom);

        // kepala
        tengah(b, Pengaturan.teks("struk.nama", "CEMILAN UMMA FAQIH"), kolom);
        tengah(b, Pengaturan.teks("struk.alamat1", "Perum. Putri Indah Permai"), kolom);
        tengah(b, Pengaturan.teks("struk.alamat2", "Tanah Merah, Batu Bara"), kolom);
        b.add(garis);

        // identitas transaksi
        b.add(isian("No", "#" + t.getId(), kolom));
        b.add(isian("Tanggal", Format.tanggalJam(t.getWaktu()), kolom));
        b.add(isian("Kasir", kasir, kolom));
        if (pelanggan != null) {
            b.add(isian("Pelanggan", pelanggan.getNama(), kolom));
        }
        b.add(garis);

        // rincian
        for (ItemKeranjang it : t.getItem()) {
            for (String baris : bungkus(it.getProduk().getNama(), kolom)) {
                b.add(baris);
            }
            String kiri = "  " + it.getJumlah() + " x " + Format.ribuan(it.getProduk().getHarga());
            b.add(kiriKanan(kiri, Format.ribuan(it.getSubtotal()), kolom));
        }
        b.add(garis);
        if (t.getDiskon() > 0) {
            b.add(kiriKanan("Subtotal", Format.ribuan(t.getSubtotal()), kolom));
            for (String baris : bungkus("Promo: " + t.getNamaPromo(), kolom)) {
                b.add(baris);
            }
            b.add(kiriKanan("  Potongan", "-" + Format.ribuan(t.getDiskon()), kolom));
            b.add(garis);
        }
        b.add(kiriKanan("TOTAL", Format.rupiah(t.getTotal()), kolom));
        if (t.getMetode() == MetodeBayar.TUNAI && t.getUangDiterima() != null) {
            b.add(kiriKanan("Tunai", Format.ribuan(t.getUangDiterima()), kolom));
            b.add(kiriKanan("Kembali", Format.ribuan(t.getKembalian()), kolom));
        } else if (t.getMetode() != MetodeBayar.TUNAI) {
            b.add(kiriKanan("Bayar", t.getMetode().getLabel(), kolom));
        }
        b.add(garis);

        // promo
        if (pelanggan != null && status != null) {
            b.add("Struk promo: " + status.getJumlahStruk() + " dari " + status.getSyarat());
            if (status.isLayak()) {
                tengah(b, "SELAMAT! Anda berhak hadiah promo. Tukarkan di kasir.", kolom);
            }
            b.add(garis);
        }

        // penutup
        tengah(b, Pengaturan.teks("struk.footer", "Terima kasih, selamat menikmati"), kolom);
        b.add("");
        return b;
    }

    // ---------- pembantu tata letak ----------
    static String ulang(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    /** "Label    : nilai", nilai dipotong bila terlalu panjang. */
    static String isian(String label, String nilai, int kolom) {
        String awal = String.format("%-9s: ", label);
        int sisa = Math.max(1, kolom - awal.length());
        return awal + (nilai.length() > sisa ? nilai.substring(0, sisa) : nilai);
    }

    static String kiriKanan(String kiri, String kanan, int kolom) {
        int ruang = kolom - kiri.length() - kanan.length();
        if (ruang < 1) {
            int sisa = Math.max(1, kolom - kanan.length() - 1);
            kiri = kiri.length() > sisa ? kiri.substring(0, sisa) : kiri;
            ruang = Math.max(1, kolom - kiri.length() - kanan.length());
        }
        return kiri + ulang(' ', ruang) + kanan;
    }

    static void tengah(List<String> hasil, String teks, int kolom) {
        for (String baris : bungkus(teks, kolom)) {
            int kiri = Math.max(0, (kolom - baris.length()) / 2);
            hasil.add(ulang(' ', kiri) + baris);
        }
    }

    /** Memecah teks per kata agar tiap baris tidak melebihi lebar. */
    static List<String> bungkus(String teks, int lebar) {
        List<String> hasil = new ArrayList<String>();
        StringBuilder baris = new StringBuilder();
        for (String kata : teks.split("\\s+")) {
            while (kata.length() > lebar) { // kata sangat panjang dipotong
                if (baris.length() > 0) {
                    hasil.add(baris.toString());
                    baris.setLength(0);
                }
                hasil.add(kata.substring(0, lebar));
                kata = kata.substring(lebar);
            }
            if (baris.length() > 0 && baris.length() + 1 + kata.length() > lebar) {
                hasil.add(baris.toString());
                baris.setLength(0);
            }
            if (baris.length() > 0) {
                baris.append(' ');
            }
            baris.append(kata);
        }
        if (baris.length() > 0) {
            hasil.add(baris.toString());
        }
        return hasil;
    }
}
