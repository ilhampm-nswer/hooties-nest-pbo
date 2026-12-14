package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.sqlite.SQLiteConfig;

public class KoneksiDB {
    private static final String URL = "jdbc:sqlite:hooties_nest.db";
    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static Connection getConnection() throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        return DriverManager.getConnection(URL, config.toProperties());
    }

    public static String formatTimestamp(Timestamp ts) {
        if (ts == null) {
            return null;
        }
        return ts.toLocalDateTime().format(FORMAT_WAKTU);
    }

    public static Timestamp parseTimestamp(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        try {
            return Timestamp.valueOf(LocalDateTime.parse(teks.trim(), FORMAT_WAKTU));
        } catch (Exception e) {
            try {
                return new Timestamp(Long.parseLong(teks.trim()));
            } catch (Exception ex) {
                return null;
            }
        }
    }

    public static void inisialisasiDatabase() {
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {

            st.execute("""
                CREATE TABLE IF NOT EXISTS guru (
                    id_guru INTEGER PRIMARY KEY AUTOINCREMENT,
                    nama_guru TEXT NOT NULL,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    kelompok TEXT NOT NULL
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS siswa (
                    id_siswa INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_guru INTEGER NOT NULL,
                    nama_siswa TEXT NOT NULL,
                    usia INTEGER NOT NULL,
                    kelompok TEXT NOT NULL,
                    total_bintang INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY (id_guru) REFERENCES guru(id_guru) ON DELETE CASCADE
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS materi_soal (
                    id_materi INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_guru INTEGER NOT NULL,
                    kelompok TEXT NOT NULL,
                    kategori TEXT NOT NULL,
                    judul_materi TEXT NOT NULL,
                    status_kunci TEXT NOT NULL DEFAULT 'TERKUNCI',
                    batas_waktu TEXT,
                    FOREIGN KEY (id_guru) REFERENCES guru(id_guru) ON DELETE CASCADE
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS soal (
                    id_soal INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_guru INTEGER NOT NULL,
                    id_materi INTEGER NOT NULL,
                    kelompok TEXT NOT NULL,
                    kategori TEXT NOT NULL,
                    pertanyaan TEXT NOT NULL,
                    pilihan_a TEXT NOT NULL,
                    pilihan_b TEXT NOT NULL,
                    pilihan_c TEXT NOT NULL,
                    pilihan_d TEXT NOT NULL,
                    jawaban_benar TEXT NOT NULL,
                    poin_bintang INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY (id_guru) REFERENCES guru(id_guru) ON DELETE CASCADE,
                    FOREIGN KEY (id_materi) REFERENCES materi_soal(id_materi) ON DELETE CASCADE
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS riwayat_belajar (
                    id_riwayat INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_siswa INTEGER NOT NULL,
                    id_materi INTEGER NOT NULL,
                    kelompok TEXT NOT NULL,
                    id_soal INTEGER NOT NULL,
                    skor_didapat INTEGER NOT NULL DEFAULT 0,
                    tanggal_main TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                    FOREIGN KEY (id_siswa) REFERENCES siswa(id_siswa) ON DELETE CASCADE,
                    FOREIGN KEY (id_materi) REFERENCES materi_soal(id_materi) ON DELETE CASCADE,
                    FOREIGN KEY (id_soal) REFERENCES soal(id_soal) ON DELETE CASCADE
                )
            """);

            isiDataAwalJikaKosong(st);
        } catch (SQLException e) {
            System.err.println("Gagal inisialisasi database SQLite: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void isiDataAwalJikaKosong(Statement st) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM guru")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        // Data awal 3 Wali Kelas (PAUD, TK A, TK B)
        st.execute("""
            INSERT INTO guru (nama_guru, username, password, kelompok) VALUES
            ('Bu Sari', 'paud1', '123', 'PAUD'),
            ('Bu Dewi', 'tka1', '123', 'TK A'),
            ('Pak Budi', 'tkb1', '123', 'TK B')
        """);

        // Data awal contoh Siswa per Wali Kelas
        st.execute("""
            INSERT INTO siswa (id_guru, nama_siswa, usia, kelompok, total_bintang) VALUES
            (1, 'Alya', 3, 'PAUD', 0),
            (1, 'Raka', 4, 'PAUD', 0),
            (2, 'Nadia', 5, 'TK A', 0),
            (3, 'Bima', 6, 'TK B', 0)
        """);

        // Data awal contoh Kotak Materi TERBUKA (batas waktu 30 hari ke depan)
        st.execute("""
            INSERT INTO materi_soal (id_guru, kelompok, kategori, judul_materi, status_kunci, batas_waktu) VALUES
            (1, 'PAUD', 'Warna & Bentuk', 'Sesi 1 - Mengenal Warna Dasar', 'TERBUKA', datetime('now', 'localtime', '+30 days')),
            (2, 'TK A', 'Berhitung Dasar', 'Sesi 1 - Penjumlahan Ringan', 'TERBUKA', datetime('now', 'localtime', '+30 days')),
            (3, 'TK B', 'Numerasi Bertahap', 'Sesi 1 - Hitung Persiapan SD', 'TERBUKA', datetime('now', 'localtime', '+30 days'))
        """);

        // Data awal contoh Butir Soal
        st.execute("""
            INSERT INTO soal (id_guru, id_materi, kelompok, kategori, pertanyaan, pilihan_a, pilihan_b, pilihan_c, pilihan_d, jawaban_benar, poin_bintang) VALUES
            (1, 1, 'PAUD', 'Warna & Bentuk', 'Apa warna buah apel matang?', 'Merah', 'Biru', 'Hitam', 'Ungu', 'Merah', 1),
            (1, 1, 'PAUD', 'Warna & Bentuk', 'Bentuk roda sepeda adalah...', 'Segitiga', 'Lingkaran', 'Persegi', 'Bintang', 'Lingkaran', 1),
            (2, 2, 'TK A', 'Berhitung Dasar', 'Berapakah hasil dari 2 + 3?', '4', '5', '6', '7', '5', 1),
            (3, 3, 'TK B', 'Numerasi Bertahap', 'Berapakah hasil dari 8 - 3?', '3', '4', '5', '6', '5', 1)
        """);
    }
}