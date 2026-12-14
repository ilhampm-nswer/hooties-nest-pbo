package model;

import java.sql.Timestamp;

public class RekapBelajar {
    private int idRiwayat;
    private int idSiswa;
    private String namaAnak;
    private String kelompok;
    private int idMateri;
    private String judulMateri;
    private String kategori;
    private int idSoal;
    private int skorDidapat;
    private Timestamp tanggalMain;

    public RekapBelajar() {
    }

    public RekapBelajar(int idRiwayat, int idSiswa, String namaAnak, String kelompok,
                        int idMateri, String judulMateri, String kategori,
                        int idSoal, int skorDidapat, Timestamp tanggalMain) {
        this.idRiwayat = idRiwayat;
        this.idSiswa = idSiswa;
        this.namaAnak = namaAnak;
        this.kelompok = kelompok;
        this.idMateri = idMateri;
        this.judulMateri = judulMateri;
        this.kategori = kategori;
        this.idSoal = idSoal;
        setSkorDidapat(skorDidapat);
        this.tanggalMain = tanggalMain;
    }

    public RekapBelajar(int idRiwayat, int idSiswa, String namaAnak, String kelompok,
                        int idSoal, int skorDidapat, Timestamp tanggalMain) {
        this(idRiwayat, idSiswa, namaAnak, kelompok, 0, "Materi Umum", "Umum", idSoal, skorDidapat, tanggalMain);
    }

    public int getIdRiwayat() { return idRiwayat; }
    public void setIdRiwayat(int idRiwayat) { this.idRiwayat = idRiwayat; }

    public int getIdSiswa() { return idSiswa; }
    public void setIdSiswa(int idSiswa) { this.idSiswa = idSiswa; }

    public String getNamaAnak() { return namaAnak; }
    public void setNamaAnak(String namaAnak) { this.namaAnak = namaAnak; }

    public String getKelompok() { return kelompok; }
    public void setKelompok(String kelompok) { this.kelompok = kelompok; }

    public int getIdMateri() { return idMateri; }
    public void setIdMateri(int idMateri) { this.idMateri = idMateri; }

    public String getJudulMateri() { return judulMateri; }
    public void setJudulMateri(String judulMateri) { this.judulMateri = judulMateri; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public int getIdSoal() { return idSoal; }
    public void setIdSoal(int idSoal) { this.idSoal = idSoal; }

    public int getSkorDidapat() { return skorDidapat; }
    public void setSkorDidapat(int skorDidapat) {
        if (skorDidapat < 0) {
            throw new IllegalArgumentException("Skor tidak boleh negatif.");
        }
        this.skorDidapat = skorDidapat;
    }

    public Timestamp getTanggalMain() { return tanggalMain; }
    public void setTanggalMain(Timestamp tanggalMain) { this.tanggalMain = tanggalMain; }
}