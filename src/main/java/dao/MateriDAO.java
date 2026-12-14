package dao;

import config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.MateriSoal;

public class MateriDAO implements CrudRepository<MateriSoal> {

    @Override
    public boolean tambah(MateriSoal m) {
        String sql = "INSERT INTO materi_soal (id_guru, kelompok, kategori, judul_materi, status_kunci, batas_waktu) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdGuru());
            ps.setString(2, m.getKelompok());
            ps.setString(3, m.getKategori());
            ps.setString(4, m.getJudulMateri());
            ps.setString(5, m.getStatusKunci());
            ps.setString(6, KoneksiDB.formatTimestamp(m.getBatasWaktu()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<MateriSoal> tampilkanSemua() {
        List<MateriSoal> list = new ArrayList<>();
        String sql = "SELECT * FROM materi_soal ORDER BY id_materi ASC";
        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapMateri(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean ubah(MateriSoal m) {
        return ubahPengaturanMateri(
            m.getIdMateri(),
            m.getIdGuru(),
            m.getJudulMateri(),
            m.getStatusKunci(),
            m.getBatasWaktu()
        );
    }

    @Override
    public boolean hapus(int idMateri) {
        String sql = "DELETE FROM materi_soal WHERE id_materi = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMateri);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<MateriSoal> ambilByGuruKelompokDanKategori(int idGuru, String kelompok, String kategori) {
        List<MateriSoal> list = new ArrayList<>();
        String sql = "SELECT * FROM materi_soal WHERE id_guru = ? AND kelompok = ? AND kategori = ? ORDER BY id_materi ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGuru);
            ps.setString(2, kelompok);
            ps.setString(3, kategori);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapMateri(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean tambahMateri(MateriSoal m) {
        return tambah(m);
    }

    public boolean ubahPengaturanMateri(int idMateri, int idGuru, String judulBaru, String statusKunciBaru, Timestamp batasWaktuBaru) {
        String sql = "UPDATE materi_soal SET judul_materi = ?, status_kunci = ?, batas_waktu = ? WHERE id_materi = ? AND id_guru = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, judulBaru);
            ps.setString(2, statusKunciBaru);
            ps.setString(3, KoneksiDB.formatTimestamp(batasWaktuBaru));
            ps.setInt(4, idMateri);
            ps.setInt(5, idGuru);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean hapusMateri(int idMateri, int idGuru) {
        String sql = "DELETE FROM materi_soal WHERE id_materi = ? AND id_guru = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMateri);
            ps.setInt(2, idGuru);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private MateriSoal mapMateri(ResultSet rs) throws SQLException {
        return new MateriSoal(
            rs.getInt("id_materi"),
            rs.getInt("id_guru"),
            rs.getString("kelompok"),
            rs.getString("kategori"),
            rs.getString("judul_materi"),
            rs.getString("status_kunci"),
            KoneksiDB.parseTimestamp(rs.getString("batas_waktu"))
        );
    }
}