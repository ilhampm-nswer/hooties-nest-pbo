package model;

public class Guru extends Pengguna {
    private String username;
    private String password;
    private String kelompok;

    public Guru() {
        super();
    }

    public Guru(int id, String nama, String username, String password, String kelompok) {
        super(id, nama);
        setUsername(username);
        setPassword(password);
        setKelompok(kelompok);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        this.username = username.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        this.password = password.trim();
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

    @Override
    public String getPeran() {
        return "Wali Kelas " + kelompok;
    }

    @Override
    public String getRingkasanProfil() {
        return getNama() + " (" + getPeran() + " • ID #" + getId() + ")";
    }

    @Override
    public String toString() {
        return getNama() + " (" + kelompok + ")";
    }
}