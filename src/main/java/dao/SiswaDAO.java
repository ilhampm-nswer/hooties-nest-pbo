package dao;

import config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Siswa;

public class SiswaDAO implements CrudRepository<Siswa> {

    @Override
    public boolean tambah(Siswa s) {
        String sql = "INSERT INTO siswa (id_guru, nama_siswa, usia, kelompok, total_bintang) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getIdGuru());
            ps.setString(2, s.getNama());
            ps.setInt(3, s.getUsia());
            ps.setString(4, s.getKelompok());
            ps.setInt(5, s.getTotalBintang());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Siswa> tampilkanSemua() {
        List<Siswa> list = new ArrayList<>();
        String sql = "SELECT * FROM siswa ORDER BY kelompok ASC, nama_siswa ASC";
        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapSiswa(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean ubah(Siswa s) {
        String sql = "UPDATE siswa SET nama_siswa = ?, usia = ? WHERE id_siswa = ? AND id_guru = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getNama());
            ps.setInt(2, s.getUsia());
            ps.setInt(3, s.getId());
            ps.setInt(4, s.getIdGuru());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean hapus(int idSiswa) {
        String sql = "DELETE FROM siswa WHERE id_siswa = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSiswa);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Siswa> ambilByKelompokDanGuru(String kelompok, int idGuru) {
        List<Siswa> list = new ArrayList<>();
        String sql = "SELECT * FROM siswa WHERE kelompok = ? AND id_guru = ? ORDER BY nama_siswa ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kelompok);
            ps.setInt(2, idGuru);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSiswa(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Siswa> ambilByKelompok(String kelompok) {
        List<Siswa> list = new ArrayList<>();
        String sql = "SELECT * FROM siswa WHERE kelompok = ? ORDER BY nama_siswa ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kelompok);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSiswa(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean hapusByKelompokDanGuru(String kelompok, int idSiswa, int idGuru) {
        String sql = "DELETE FROM siswa WHERE id_siswa = ? AND kelompok = ? AND id_guru = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSiswa);
            ps.setString(2, kelompok);
            ps.setInt(3, idGuru);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean tambahBintang(String kelompok, int idSiswa, int tambahanBintang) {
        String sql = "UPDATE siswa SET total_bintang = total_bintang + ? WHERE id_siswa = ? AND kelompok = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tambahanBintang);
            ps.setInt(2, idSiswa);
            ps.setString(3, kelompok);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Siswa mapSiswa(ResultSet rs) throws SQLException {
        return new Siswa(
            rs.getInt("id_siswa"),
            rs.getInt("id_guru"),
            rs.getString("nama_siswa"),
            rs.getInt("usia"),
            rs.getString("kelompok"),
            rs.getInt("total_bintang")
        );
    }
}