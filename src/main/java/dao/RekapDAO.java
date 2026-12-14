package dao;

import config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.RekapBelajar;

public class RekapDAO {

    public boolean simpanRiwayat(int idSiswa, int idMateri, String kelompok, int idSoal, int skorDidapat) {
        String sql = "INSERT INTO riwayat_belajar (id_siswa, id_materi, kelompok, id_soal, skor_didapat) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSiswa);
            ps.setInt(2, idMateri);
            ps.setString(3, kelompok);
            ps.setInt(4, idSoal);
            ps.setInt(5, skorDidapat);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Set<Integer> ambilIdSoalSudahDikerjakan(String kelompok, int idSiswa) {
        Set<Integer> setIdSoal = new HashSet<>();
        String sql = "SELECT DISTINCT id_soal FROM riwayat_belajar WHERE kelompok = ? AND id_siswa = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kelompok);
            ps.setInt(2, idSiswa);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    setIdSoal.add(rs.getInt("id_soal"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return setIdSoal;
    }

    public List<RekapBelajar> ambilRekapBySiswa(String kelompok, int idSiswa) {
        List<RekapBelajar> list = new ArrayList<>();
        String sql = "SELECT r.id_riwayat, r.id_siswa, s.nama_siswa, r.kelompok, " +
                     "COALESCE(m.id_materi, 0) AS id_materi, " +
                     "COALESCE(m.judul_materi, 'Materi Umum') AS judul_materi, " +
                     "COALESCE(q.kategori, 'Umum') AS kategori, " +
                     "r.id_soal, r.skor_didapat, r.tanggal_main " +
                     "FROM riwayat_belajar r " +
                     "JOIN siswa s ON r.id_siswa = s.id_siswa " +
                     "LEFT JOIN soal q ON r.id_soal = q.id_soal " +
                     "LEFT JOIN materi_soal m ON COALESCE(r.id_materi, q.id_materi) = m.id_materi " +
                     "WHERE r.kelompok = ? AND r.id_siswa = ? " +
                     "ORDER BY q.kategori ASC, m.id_materi ASC, r.tanggal_main ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kelompok);
            ps.setInt(2, idSiswa);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RekapBelajar(
                        rs.getInt("id_riwayat"),
                        rs.getInt("id_siswa"),
                        rs.getString("nama_siswa"),
                        rs.getString("kelompok"),
                        rs.getInt("id_materi"),
                        rs.getString("judul_materi"),
                        rs.getString("kategori"),
                        rs.getInt("id_soal"),
                        rs.getInt("skor_didapat"),
                        KoneksiDB.parseTimestamp(rs.getString("tanggal_main"))
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean resetPengerjaanSiswa(int idSiswa, String kelompok, String kategori, int totalBintangDikurangi) {
        String sqlHapusRiwayat = "DELETE FROM riwayat_belajar " +
                                 "WHERE id_siswa = ? AND kelompok = ? " +
                                 "AND id_soal IN (SELECT id_soal FROM soal WHERE kategori = ?)";

        String sqlKurangiBintang = "UPDATE siswa " +
                                   "SET total_bintang = MAX(0, total_bintang - ?) " +
                                   "WHERE id_siswa = ? AND kelompok = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlHapusRiwayat);
                 PreparedStatement ps2 = conn.prepareStatement(sqlKurangiBintang)) {

                ps1.setInt(1, idSiswa);
                ps1.setString(2, kelompok);
                ps1.setString(3, kategori);
                ps1.executeUpdate();

                ps2.setInt(1, totalBintangDikurangi);
                ps2.setInt(2, idSiswa);
                ps2.setString(3, kelompok);
                ps2.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}