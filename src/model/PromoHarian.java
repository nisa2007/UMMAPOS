package model;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import util.Format;

/** Aturan promo yang berlaku pada hari-hari tertentu: diskon persen atau potongan rupiah dari total belanja. */
public class PromoHarian {

    public enum Jenis { PERSEN, RUPIAH }

    public enum Target { SEMUA, KATEGORI, PRODUK }

    private static final String[] NAMA_HARI = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};

    private final int id;
    private final String nama;
    private final Jenis jenis;
    private final int nilai;
    private final int minBelanja;
    private final Target target;
    private final String targetNilai;
    private final Set<DayOfWeek> hari;
    private final boolean aktif;

    public PromoHarian(int id, String nama, Jenis jenis, int nilai, int minBelanja, Target target,
            String targetNilai, Set<DayOfWeek> hari, boolean aktif) {
        this.id = id;
        this.nama = nama == null ? "" : nama.trim();
        this.jenis = jenis;
        this.nilai = nilai;
        this.minBelanja = minBelanja;
        this.target = target;
        this.targetNilai = targetNilai;
        this.hari = hari.isEmpty() ? EnumSet.noneOf(DayOfWeek.class) : EnumSet.copyOf(hari);
        this.aktif = aktif;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public Jenis getJenis() { return jenis; }
    public int getNilai() { return nilai; }
    public int getMinBelanja() { return minBelanja; }
    public Target getTarget() { return target; }
    public String getTargetNilai() { return targetNilai; }
    public Set<DayOfWeek> getHari() { return Collections.unmodifiableSet(hari); }
    public boolean isAktif() { return aktif; }

    public boolean berlakuPada(DayOfWeek h) {
        return aktif && hari.contains(h);
    }

    /** Besar potongan untuk isi keranjang ini; 0 bila syarat belum terpenuhi. */
    public int hitungDiskon(List<ItemKeranjang> item) {
        int subtotal = 0;
        int dasar = 0; // bagian belanja yang kena diskon persen
        for (ItemKeranjang it : item) {
            subtotal += it.getSubtotal();
            if (jenis == Jenis.PERSEN && cocok(it.getProduk())) {
                dasar += it.getSubtotal();
            }
        }
        if (subtotal <= 0 || subtotal < minBelanja) {
            return 0;
        }
        if (jenis == Jenis.RUPIAH) {
            return Math.min(nilai, subtotal);
        }
        return (int) ((long) dasar * nilai / 100);
    }

    private boolean cocok(Produk p) {
        switch (target) {
            case KATEGORI:
                return p.getKategori().equalsIgnoreCase(targetNilai);
            case PRODUK:
                return p.getKode().equals(targetNilai);
            default:
                return true;
        }
    }

    // ---------- teks ----------
    /** @param namaMenu pemetaan kode menu ke nama (boleh null). */
    public String ringkas(Map<String, String> namaMenu) {
        StringBuilder sb = new StringBuilder();
        if (jenis == Jenis.RUPIAH) {
            sb.append("Potongan ").append(Format.rupiah(nilai));
        } else {
            sb.append("Diskon ").append(nilai).append("% ");
            if (target == Target.SEMUA) {
                sb.append("semua menu");
            } else if (target == Target.KATEGORI) {
                sb.append("kategori ").append(targetNilai);
            } else {
                String n = namaMenu == null ? null : namaMenu.get(targetNilai);
                sb.append(n == null ? targetNilai : n);
            }
        }
        if (minBelanja > 0) {
            sb.append(" (min. belanja ").append(Format.rupiah(minBelanja)).append(")");
        }
        return sb.toString();
    }

    public String hariTeks() {
        if (hari.size() == 7) {
            return "Setiap hari";
        }
        List<String> teks = new ArrayList<String>();
        for (DayOfWeek h : hari) {
            String penuh = NAMA_HARI[h.getValue() - 1];
            teks.add(hari.size() <= 2 ? penuh : penuh.substring(0, 3));
        }
        return String.join(", ", teks);
    }

    // ---------- penyimpanan hari sebagai "1,5,7" ----------
    public String hariAngka() {
        List<String> a = new ArrayList<String>();
        for (DayOfWeek h : hari) {
            a.add(String.valueOf(h.getValue()));
        }
        return String.join(",", a);
    }

    public static Set<DayOfWeek> hariDariAngka(String teks) {
        Set<DayOfWeek> h = EnumSet.noneOf(DayOfWeek.class);
        if (teks != null) {
            for (String s : teks.split(",")) {
                try {
                    h.add(DayOfWeek.of(Integer.parseInt(s.trim())));
                } catch (RuntimeException e) {
                    // nilai rusak diabaikan
                }
            }
        }
        return h;
    }

    public static String namaHari(DayOfWeek h) {
        return NAMA_HARI[h.getValue() - 1];
    }
}
