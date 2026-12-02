package kontrol;

import aturan.AturanPromo;
import basisdata.PelangganDAO;
import java.util.List;
import model.Pelanggan;
import model.RingkasanPelanggan;

public class KontrolPelanggan {

    private final PelangganDAO dao;
    private final AturanPromo aturan;
    private final PusatPerubahan pusat;

    public KontrolPelanggan(PelangganDAO dao, AturanPromo aturan, PusatPerubahan pusat) {
        this.dao = dao;
        this.aturan = aturan;
        this.pusat = pusat;
    }

    public AturanPromo getAturan() {
        return aturan;
    }

    public List<RingkasanPelanggan> daftar(String kata) {
        return dao.ringkasan(kata == null ? "" : kata.trim());
    }

    public Pelanggan tambah(String nama, String noHp) {
        Pelanggan p = dao.tambah(periksaNama(nama), periksaNoHp(noHp));
        pusat.umumkan(PusatPerubahan.Topik.PELANGGAN);
        return p;
    }

    public void ubah(int id, String nama, String noHp) {
        dao.ubah(id, periksaNama(nama), periksaNoHp(noHp));
        pusat.umumkan(PusatPerubahan.Topik.PELANGGAN);
        pusat.umumkan(PusatPerubahan.Topik.PROMO);
    }

    static String periksaNama(String nama) {
        String n = nama == null ? "" : nama.trim();
        if (n.isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi");
        }
        return n;
    }

    static String periksaNoHp(String noHp) {
        String hp = noHp == null ? "" : noHp.replaceAll("[\\s-]", "");
        if (!hp.matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException("No. HP harus 8 sampai 15 angka, contoh 081234567890");
        }
        return hp;
    }
}
