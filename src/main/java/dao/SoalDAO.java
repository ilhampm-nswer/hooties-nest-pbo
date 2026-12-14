package dao;

import config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Soal;

public class SoalDAO implements CrudRepository<Soal> {

    @Override
    public boolean tambah(Soal s) {
        String sql = "INSERT INTO soal (id_guru, id_materi, kelompok, kategori, pertanyaan, pilihan_a, pilihan_b, pilihan_c, pilihan_d, jawaban_benar, poin_bintang) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getIdGuru());
            ps.setInt(2, s.getIdMateri());
            ps.setString(3, s.getKelompok());
            ps.setString(4, s.getKategori());
            ps.setString(5, s.getPertanyaan());
            ps.setString(6, s.getPilihanA());
            ps.setString(7, s.getPilihanB());
            ps.setString(8, s.getPilihanC());
            ps.setString(9, s.getPilihanD());
            ps.setString(10, s.getJawabanBenar());
            ps.setInt(11, s.getBobotBintang());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Soal> tampilkanSemua() {
        List<Soal> list = new ArrayList<>();
        String sql = "SELECT s.*, m.judul_materi FROM soal s " +
                     "LEFT JOIN materi_soal m ON s.id_materi = m.id_materi " +
                     "ORDER BY s.id_soal ASC";
        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapSoal(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean ubah(Soal s) {
        String sql = "UPDATE soal SET id_materi=?, kelompok=?, kategori=?, pertanyaan=?, pilihan_a=?, pilihan_b=?, pilihan_c=?, pilihan_d=?, jawaban_benar=? " +
                     "WHERE id_soal=? AND id_guru=?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getIdMateri());
            ps.setString(2, s.getKelompok());
            ps.setString(3, s.getKategori());
            ps.setString(4, s.getPertanyaan());
            ps.setString(5, s.getPilihanA());
            ps.setString(6, s.getPilihanB());
            ps.setString(7, s.getPilihanC());
            ps.setString(8, s.getPilihanD());
            ps.setString(9, s.getJawabanBenar());
            ps.setInt(10, s.getIdSoal());
            ps.setInt(11, s.getIdGuru());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean hapus(int idSoal) {
        String sql = "DELETE FROM soal WHERE id_soal = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSoal);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Soal> ambilByIdMateri(int idMateri) {
        List<Soal> list = new ArrayList<>();
        String sql = "SELECT s.*, m.judul_materi FROM soal s " +
                     "LEFT JOIN materi_soal m ON s.id_materi = m.id_materi " +
                     "WHERE s.id_materi = ? ORDER BY s.id_soal ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMateri);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSoal(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean tambah(Soal s, int idGuru) {
        s.setIdGuru(idGuru);
        return tambah(s);
    }

    public boolean ubah(Soal s, int idGuru) {
        s.setIdGuru(idGuru);
        return ubah(s);
    }

    public boolean hapus(int idSoal, int idGuru) {
        String sql = "DELETE FROM soal WHERE id_soal = ? AND id_guru = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSoal);
            ps.setInt(2, idGuru);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Soal mapSoal(ResultSet rs) throws SQLException {
        return new Soal(
            rs.getInt("id_soal"),
            rs.getInt("id_guru"),
            rs.getInt("id_materi"),
            rs.getString("judul_materi"),
            rs.getString("kelompok"),
            rs.getString("kategori"),
            rs.getString("pertanyaan"),
            rs.getString("pilihan_a"),
            rs.getString("pilihan_b"),
            rs.getString("pilihan_c"),
            rs.getString("pilihan_d"),
            rs.getString("jawaban_benar"),
            rs.getInt("poin_bintang")
        );
    }
}