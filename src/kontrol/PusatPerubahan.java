package kontrol;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Penghubung antarlayar (pola OBSERVER sederhana).
 * Contoh: setelah transaksi tersimpan, layar Promo dan Laporan ikut menyegarkan diri.
 */
public class PusatPerubahan {

    public enum Topik { TRANSAKSI, PROMO, STOK, PELANGGAN, MENU, PROMO_HARIAN }

    private final Map<Topik, List<Runnable>> pendengar = new EnumMap<Topik, List<Runnable>>(Topik.class);

    public void daftar(Topik topik, Runnable aksi) {
        List<Runnable> daftar = pendengar.get(topik);
        if (daftar == null) {
            daftar = new ArrayList<Runnable>();
            pendengar.put(topik, daftar);
        }
        daftar.add(aksi);
    }

    public void umumkan(Topik topik) {
        List<Runnable> daftar = pendengar.get(topik);
        if (daftar == null) {
            return;
        }
        for (Runnable aksi : new ArrayList<Runnable>(daftar)) {
            aksi.run();
        }
    }
}
