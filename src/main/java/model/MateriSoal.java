package model;

import java.sql.Timestamp;

public class MateriSoal {
    private int idMateri;
    private int idGuru;
    private String kelompok;
    private String kategori;
    private String judulMateri;
    private String statusKunci;
    private Timestamp batasWaktu;

    public MateriSoal() {
    }

    public MateriSoal(int idMateri, int idGuru, String kelompok, String kategori,
                      String judulMateri, String statusKunci, Timestamp batasWaktu) {
        this.idMateri = idMateri;
        this.idGuru = idGuru;
        this.kelompok = kelompok;
        this.kategori = kategori;
        setJudulMateri(judulMateri);
        setStatusKunci(statusKunci);
        this.batasWaktu = batasWaktu;
    }

    public MateriSoal(int idMateri, String kelompok, String kategori,
                      String judulMateri, String statusKunci, Timestamp batasWaktu) {
        this(idMateri, 1, kelompok, kategori, judulMateri, statusKunci, batasWaktu);
    }

    public int getIdMateri() {
        return idMateri;
    }

    public void setIdMateri(int idMateri) {
        this.idMateri = idMateri;
    }

    public int getIdGuru() {
        return idGuru;
    }

    public void setIdGuru(int idGuru) {
        this.idGuru = idGuru;
    }

    public String getKelompok() {
        return kelompok;
    }

    public void setKelompok(String kelompok) {
        this.kelompok = kelompok;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getJudulMateri() {
        return judulMateri;
    }

    public void setJudulMateri(String judulMateri) {
        if (judulMateri == null || judulMateri.isBlank()) {
            throw new IllegalArgumentException("Judul materi tidak boleh kosong.");
        }
        this.judulMateri = judulMateri.trim();
    }

    public String getStatusKunci() {
        return statusKunci;
    }

    public void setStatusKunci(String statusKunci) {
        if (statusKunci == null || (!statusKunci.equalsIgnoreCase("TERBUKA") && !statusKunci.equalsIgnoreCase("TERKUNCI"))) {
            throw new IllegalArgumentException("Status kunci harus TERBUKA atau TERKUNCI.");
        }
        this.statusKunci = statusKunci.toUpperCase();
    }

    public Timestamp getBatasWaktu() {
        return batasWaktu;
    }

    public void setBatasWaktu(Timestamp batasWaktu) {
        this.batasWaktu = batasWaktu;
    }

    public boolean isTerkunci() {
        if ("TERKUNCI".equalsIgnoreCase(statusKunci)) {
            return true;
        }
        if (batasWaktu != null && batasWaktu.before(new Timestamp(System.currentTimeMillis()))) {
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return judulMateri + " [" + statusKunci + "]";
    }
}