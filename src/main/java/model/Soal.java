package model;

public class Soal {
    private int idSoal;
    private int idGuru;
    private int idMateri;
    private String judulMateri;
    private String kelompok;
    private String kategori;
    private String pertanyaan;
    private String pilihanA;
    private String pilihanB;
    private String pilihanC;
    private String pilihanD;
    private String jawabanBenar;
    private int bobotBintang;

    public Soal() {
    }

    // Konstruktor lengkap dengan idGuru (13 parameter)
    public Soal(int idSoal, int idGuru, int idMateri, String judulMateri, String kelompok, String kategori,
                String pertanyaan, String pilihanA, String pilihanB, String pilihanC, String pilihanD,
                String jawabanBenar, int bobotBintang) {
        this.idSoal = idSoal;
        this.idGuru = idGuru;
        this.idMateri = idMateri;
        this.judulMateri = judulMateri;
        this.kelompok = kelompok;
        this.kategori = kategori;
        setPertanyaan(pertanyaan);
        this.pilihanA = pilihanA;
        this.pilihanB = pilihanB;
        this.pilihanC = pilihanC;
        this.pilihanD = pilihanD;
        this.jawabanBenar = jawabanBenar;
        setBobotBintang(bobotBintang);
    }

    // Konstruktor kompatibilitas (12 parameter)
    public Soal(int idSoal, int idMateri, String judulMateri, String kelompok, String kategori,
                String pertanyaan, String pilihanA, String pilihanB, String pilihanC, String pilihanD,
                String jawabanBenar, int bobotBintang) {
        this(idSoal, 0, idMateri, judulMateri, kelompok, kategori,
             pertanyaan, pilihanA, pilihanB, pilihanC, pilihanD, jawabanBenar, bobotBintang);
    }

    // Konstruktor kompatibilitas lama (10 parameter)
    public Soal(int idSoal, String kelompok, String kategori,
                String pertanyaan, String pilihanA, String pilihanB, String pilihanC, String pilihanD,
                String jawabanBenar, int bobotBintang) {
        this(idSoal, 0, 0, "", kelompok, kategori,
             pertanyaan, pilihanA, pilihanB, pilihanC, pilihanD, jawabanBenar, bobotBintang);
    }

    public int getIdSoal() { return idSoal; }
    public void setIdSoal(int idSoal) { this.idSoal = idSoal; }

    public int getIdGuru() { return idGuru; }
    public void setIdGuru(int idGuru) { this.idGuru = idGuru; }

    public int getIdMateri() { return idMateri; }
    public void setIdMateri(int idMateri) { this.idMateri = idMateri; }

    public String getJudulMateri() { return judulMateri; }
    public void setJudulMateri(String judulMateri) { this.judulMateri = judulMateri; }

    public String getKelompok() { return kelompok; }
    public void setKelompok(String kelompok) { this.kelompok = kelompok; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getPertanyaan() { return pertanyaan; }
    public void setPertanyaan(String pertanyaan) {
        if (pertanyaan == null || pertanyaan.isBlank()) {
            throw new IllegalArgumentException("Pertanyaan soal tidak boleh kosong.");
        }
        this.pertanyaan = pertanyaan.trim();
    }

    public String getPilihanA() { return pilihanA; }
    public void setPilihanA(String pilihanA) { this.pilihanA = pilihanA; }

    public String getPilihanB() { return pilihanB; }
    public void setPilihanB(String pilihanB) { this.pilihanB = pilihanB; }

    public String getPilihanC() { return pilihanC; }
    public void setPilihanC(String pilihanC) { this.pilihanC = pilihanC; }

    public String getPilihanD() { return pilihanD; }
    public void setPilihanD(String pilihanD) { this.pilihanD = pilihanD; }

    public String getJawabanBenar() { return jawabanBenar; }
    public void setJawabanBenar(String jawabanBenar) { this.jawabanBenar = jawabanBenar; }

    public int getBobotBintang() { return bobotBintang; }
    public void setBobotBintang(int bobotBintang) {
        if (bobotBintang < 0) {
            throw new IllegalArgumentException("Bobot bintang tidak boleh negatif.");
        }
        this.bobotBintang = bobotBintang;
    }

    public int getPoinBintang() { return bobotBintang; }
    public void setPoinBintang(int poinBintang) { setBobotBintang(poinBintang); }
}