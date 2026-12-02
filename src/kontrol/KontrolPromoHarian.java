package kontrol;

import basisdata.PromoHarianDAO;
import java.time.DayOfWeek;
import java.util.List;
import model.ItemKeranjang;
import model.PotonganPromo;
import model.PromoHarian;

/** Pengelolaan promo harian (khusus pemilik) dan pemilihan promo terbaik untuk sebuah pesanan. */
public class KontrolPromoHarian {

    private final PromoHarianDAO dao;
    private final PusatPerubahan pusat;

    public KontrolPromoHarian(PromoHarianDAO dao, PusatPerubahan pusat) {
        this.dao = dao;
        this.pusat = pusat;
    }

    public List<PromoHarian> semua() {
        return dao.semua();
    }

    /**
     * Dari semua promo yang aktif pada hari itu, dipilih SATU yang paling menguntungkan pelanggan.
     * Promo tidak ditumpuk agar potongan tidak berlipat.
     *
     * @return null bila tidak ada promo yang berlaku
     */
    public PotonganPromo terbaik(List<ItemKeranjang> item, DayOfWeek hari) {
        PotonganPromo hasil = null;
        for (PromoHarian p : dao.semua()) {
            if (!p.berlakuPada(hari)) {
                continue;
            }
            int d = p.hitungDiskon(item);
            if (d > 0 && (hasil == null || d > hasil.getJumlah())) {
                hasil = new PotonganPromo(p.getNama(), d);
            }
        }
        return hasil;
    }

    public void tambah(PromoHarian p) {
        periksa(p);
        dao.tambah(p);
        pusat.umumkan(PusatPerubahan.Topik.PROMO_HARIAN);
    }

    public void ubah(PromoHarian p) {
        periksa(p);
        dao.ubah(p);
        pusat.umumkan(PusatPerubahan.Topik.PROMO_HARIAN);
    }

    public void setAktif(int id, boolean aktif) {
        dao.setAktif(id, aktif);
        pusat.umumkan(PusatPerubahan.Topik.PROMO_HARIAN);
    }

    /** Aman dihapus: transaksi lama menyimpan salinan nama dan besar potongannya sendiri. */
    public void hapus(int id) {
        dao.hapus(id);
        pusat.umumkan(PusatPerubahan.Topik.PROMO_HARIAN);
    }

    private static void periksa(PromoHarian p) {
        if (p.getNama().isEmpty()) {
            throw new IllegalArgumentException("Nama promo wajib diisi");
        }
        if (p.getNama().length() > 60) {
            throw new IllegalArgumentException("Nama promo maksimal 60 karakter");
        }
        if (p.getJenis() == PromoHarian.Jenis.PERSEN) {
            if (p.getNilai() < 1 || p.getNilai() > 100) {
                throw new IllegalArgumentException("Diskon persen harus antara 1 dan 100");
            }
        } else if (p.getNilai() <= 0) {
            throw new IllegalArgumentException("Potongan rupiah harus lebih dari 0");
        }
        if (p.getMinBelanja() < 0) {
            throw new IllegalArgumentException("Minimal belanja tidak boleh negatif");
        }
        if (p.getHari().isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal satu hari berlaku");
        }
        if (p.getJenis() == PromoHarian.Jenis.PERSEN && p.getTarget() != PromoHarian.Target.SEMUA
                && (p.getTargetNilai() == null || p.getTargetNilai().trim().isEmpty())) {
            throw new IllegalArgumentException("Pilih kategori atau menu yang mendapat diskon");
        }
    }
}
