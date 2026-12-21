package view;

import model.Guru;
import model.Pengguna;
import javax.swing.*;
import java.awt.*;

public class GuruPanelFrame extends JFrame {
    private final Guru guruAktif; // Isolasi hak akses berdasarkan idGuru

    private JTextField txtPertanyaan, txtOpsiA, txtOpsiB, txtOpsiC, txtOpsiD;
    private JComboBox<String> cbKunci;

    public GuruPanelFrame(Guru guruAktif) {
        this.guruAktif = guruAktif;

        setTitle("Panel Wali Kelas — " + guruAktif.getNama());
        setSize(900, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header menampilkan hasil Polimorfisme dari abstract class Pengguna
        Pengguna p = guruAktif;
        JLabel lblHeader = new JLabel("  " + p.getRingkasanProfil());
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblHeader, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Kelola Siswa", new JPanel());
        tabs.addTab("Kotak Materi & Bank Soal", buatPanelFormBankSoal());
        tabs.addTab("Rekap & Ekspor CSV/ZIP", new JPanel());
        tabs.addTab("Rekap Kunci Jawaban", new JPanel());
        tabs.addTab("Profil & Akun Guru", new JPanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buatPanelFormBankSoal() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Tambah / Edit Butir Soal"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        txtPertanyaan = new JTextField(30);
        txtOpsiA = new JTextField(20);
        txtOpsiB = new JTextField(20);
        txtOpsiC = new JTextField(20);
        txtOpsiD = new JTextField(20);
        cbKunci = new JComboBox<>(new String[]{"A", "B", "C", "D"});

        JButton btnSimpan = new JButton("Simpan Soal");
        btnSimpan.addActionListener(e -> validasiDanSimpanSoal());

        int row = 0;
        addField(panel, g, row++, "Pertanyaan:", txtPertanyaan);
        addField(panel, g, row++, "Opsi A:", txtOpsiA);
        addField(panel, g, row++, "Opsi B:", txtOpsiB);
        addField(panel, g, row++, "Opsi C:", txtOpsiC);
        addField(panel, g, row++, "Opsi D:", txtOpsiD);
        addField(panel, g, row++, "Kunci Jawaban:", cbKunci);

        g.gridx = 1; g.gridy = row;
        panel.add(btnSimpan, g);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx = 0; g.gridy = row;
        panel.add(new JLabel(label), g);
        g.gridx = 1; g.gridy = row;
        panel.add(field, g);
    }

    // Validasi ketat sesuai tugas Anggota 1
    private void validasiDanSimpanSoal() {
        String tanya = txtPertanyaan.getText().trim();
        String a = txtOpsiA.getText().trim();
        String b = txtOpsiB.getText().trim();
        String c = txtOpsiC.getText().trim();
        String d = txtOpsiD.getText().trim();

        // 1. Cegah form kosong
        if (tanya.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Semua kolom pertanyaan dan opsi A, B, C, D wajib diisi!",
                    "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Jamin teks kunci jawaban selalu cocok dengan salah satu opsi A, B, C, atau D
        String pilihKunci = (String) cbKunci.getSelectedItem();
        String teksKunci = switch (pilihKunci) {
            case "A" -> a;
            case "B" -> b;
            case "C" -> c;
            default -> d;
        };

        try {
            // TODO: Buat objek Soal dengan idGuru = guruAktif.getId() & simpan via SoalDAO.insert(soal)
            JOptionPane.showMessageDialog(this,
                    "Soal berhasil disimpan!\nKunci terpilih: " + pilihKunci + " (" + teksKunci + ")",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            // Menangkap validasi dari setter Model (Encapsulation) milik Anggota 2
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Validasi Model", JOptionPane.ERROR_MESSAGE);
        }
    }
}