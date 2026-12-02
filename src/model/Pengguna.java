package model;

public class Pengguna {

    private final int id;
    private final String username;
    private final String nama;
    private final String peran;

    public Pengguna(int id, String username, String nama, String peran) {
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.peran = peran;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getNama() { return nama; }
    public String getPeran() { return peran; }

    public boolean isPemilik() {
        return "PEMILIK".equalsIgnoreCase(peran);
    }
}
