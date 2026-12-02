package kontrol;

import aturan.AturanPromo;
import basisdata.PelangganDAO;
import basisdata.PromoDAO;
import java.util.List;
import model.KlaimPromo;
import model.Pelanggan;
import model.Pengguna;
import model.StatusPromo;

public class KontrolPromo {

    private final PromoDAO promoDAO;
    private final PelangganDAO pelangganDAO;
    private final Pengguna pengguna;
    private final AturanPromo aturan;
    private final PusatPerubahan pusat;

    public KontrolPromo(PromoDAO promoDAO, PelangganDAO pelangganDAO, Pengguna pengguna,
            AturanPromo aturan, PusatPerubahan pusat) {
        this.promoDAO = promoDAO;
        this.pelangganDAO = pelangganDAO;
        this.pengguna = pengguna;
        this.aturan = aturan;
        this.pusat = pusat;
    }

    public AturanPromo getAturan() {
        return aturan;
    }

    public List<Pelanggan> cari(String kata) {
        return pelangganDAO.cari(kata.trim());
    }

    public StatusPromo status(Pelanggan p) {
        return new StatusPromo(p, promoDAO.hitungStrukBelumKlaim(p.getId()), aturan.getSyarat());
    }

    /** @throws IllegalStateException bila struk belum cukup. */
    public void klaim(Pelanggan p) {
        boolean berhasil = promoDAO.klaim(p.getId(), pengguna.getId(), aturan.getSyarat(), aturan.getHadiah());
        if (!berhasil) {
            throw new IllegalStateException("Struk " + p.getNama() + " belum mencapai " + aturan.getSyarat());
        }
        pusat.umumkan(PusatPerubahan.Topik.PROMO);
    }

    public List<KlaimPromo> riwayat(Pelanggan p) {
        return promoDAO.riwayat(p.getId());
    }
}
