package model;

public abstract class Pengguna {
    private int id;
    private String nama;

    public Pengguna() {
    }

    public Pengguna(int id, String nama) {
        setId(id);
        setNama(nama);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID tidak boleh bernilai negatif.");
        }
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    // Abstract method untuk memaksa kelas turunan menerapkan polimorfisme
    public abstract String getPeran();

    public abstract String getRingkasanProfil();
}