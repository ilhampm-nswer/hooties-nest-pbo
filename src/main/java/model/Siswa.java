package model;

public class Siswa extends Pengguna {
    private int idGuru;
    private int usia;
    private String kelompok;
    private int totalBintang;

    public Siswa() {
        super();
    }

    public Siswa(int id, int idGuru, String nama, int usia, String kelompok, int totalBintang) {
        super(id, nama);
        setIdGuru(idGuru);
        setUsia(usia);
        setKelompok(kelompok);
        setTotalBintang(totalBintang);
    }

    public Siswa(int id, String nama, int usia, String kelompok, int totalBintang) {
        this(id, 1, nama, usia, kelompok, totalBintang);
    }

    public int getIdGuru() {
        return idGuru;
    }

    public void setIdGuru(int idGuru) {
        if (idGuru < 0) {
            throw new IllegalArgumentException("ID Guru tidak valid.");
        }
        this.idGuru = idGuru;
    }

    public int getUsia() {
        return usia;
    }

    public void setUsia(int usia) {
        if (usia < 2 || usia > 7) {
            throw new IllegalArgumentException("Usia anak harus berada di rentang 2 sampai 7 tahun.");
        }
        this.usia = usia;
    }

    public String getKelompok() {
        return kelompok;
    }

    public void setKelompok(String kelompok) {
        if (kelompok == null || (!kelompok.equals("PAUD") && !kelompok.equals("TK A") && !kelompok.equals("TK B"))) {
            throw new IllegalArgumentException("Kelompok harus PAUD, TK A, atau TK B.");
        }
        this.kelompok = kelompok;
    }

    public int getTotalBintang() {
        return totalBintang;
    }

    public void setTotalBintang(int totalBintang) {
        if (totalBintang < 0) {
            throw new IllegalArgumentException("Total bintang tidak boleh negatif.");
        }
        this.totalBintang = totalBintang;
    }

    @Override
    public String getPeran() {
        return "Siswa " + kelompok;
    }

    @Override
    public String getRingkasanProfil() {
        return getNama() + " (" + getPeran() + " • Usia " + usia + " thn • " + totalBintang + " Bintang)";
    }

    @Override
    public String toString() {
        return getNama() + " (" + usia + " thn)";
    }
}