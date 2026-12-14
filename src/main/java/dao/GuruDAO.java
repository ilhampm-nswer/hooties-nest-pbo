package dao;

import config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Guru;

public class GuruDAO implements CrudRepository<Guru> {

    public Guru login(String username, String password) {
        String sql = "SELECT * FROM guru WHERE username = ? AND password = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapGuru(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean tambah(Guru guru) {
        String sql = "INSERT INTO guru (nama_guru, username, password, kelompok) VALUES (?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, guru.getNama());
            ps.setString(2, guru.getUsername());
            ps.setString(3, guru.getPassword());
            ps.setString(4, guru.getKelompok());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Guru> tampilkanSemua() {
        List<Guru> list = new ArrayList<>();
        String sql = "SELECT * FROM guru " +
                     "ORDER BY CASE kelompok " +
                     "WHEN 'PAUD' THEN 1 WHEN 'TK A' THEN 2 WHEN 'TK B' THEN 3 ELSE 4 END, id_guru ASC";
        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapGuru(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean ubah(Guru guru) {
        String sql = "UPDATE guru SET nama_guru = ?, username = ?, password = ? WHERE id_guru = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, guru.getNama());
            ps.setString(2, guru.getUsername());
            ps.setString(3, guru.getPassword());
            ps.setInt(4, guru.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean hapus(int idGuru) {
        String sql = "DELETE FROM guru WHERE id_guru = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGuru);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Guru> ambilSemuaGuru() {
        return tampilkanSemua();
    }

    public List<Guru> ambilGuruByKelompok(String kelompok) {
        List<Guru> list = new ArrayList<>();
        String sql = "SELECT * FROM guru WHERE kelompok = ? ORDER BY id_guru ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kelompok);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapGuru(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean tambahGuru(Guru guru) {
        return tambah(guru);
    }

    public boolean updateProfil(Guru guru) {
        return ubah(guru);
    }

    public boolean hapusGuru(int idGuru) {
        return hapus(idGuru);
    }

    private Guru mapGuru(ResultSet rs) throws SQLException {
        return new Guru(
            rs.getInt("id_guru"),
            rs.getString("nama_guru"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("kelompok")
        );
    }
}