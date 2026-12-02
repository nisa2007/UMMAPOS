package model;

import java.time.LocalDateTime;

public class KlaimPromo {

    private final int id;
    private final LocalDateTime waktu;
    private final String hadiah;

    public KlaimPromo(int id, LocalDateTime waktu, String hadiah) {
        this.id = id;
        this.waktu = waktu;
        this.hadiah = hadiah;
    }

    public int getId() { return id; }
    public LocalDateTime getWaktu() { return waktu; }
    public String getHadiah() { return hadiah; }
}
