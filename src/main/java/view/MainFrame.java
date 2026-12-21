package view;

import model.Guru;
import model.Pengguna;
import model.Siswa;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JComboBox<String> cbKelompokUsia;
    private JComboBox<Guru> cbWaliKelas;
    private JComboBox<Siswa> cbNamaAnak;
    private JLabel lblInfoProfil; // Menampilkan hasil Polimorfisme
    private JLabel lblBintang;
    private JPanel panelKotakMateri;

    public MainFrame() {
        setTitle("HootiesNest — Belajar Sambil Bermain");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initHeader();
        initFilterPanel();
        initMateriGrid();
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(45, 110, 175));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("🦉 HootiesNest — Mode Belajar Anak");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JButton btnLoginGuru = new JButton("Panel Wali Kelas");
        btnLoginGuru.setFocusPainted(false);
        btnLoginGuru.addActionListener(e -> bukaDialogLoginGuru());

        header.add(title, BorderLayout.WEST);
        header.add(btnLoginGuru, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    private void initFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Pilih Konteks Belajar"));

        cbKelompokUsia = new JComboBox<>(new String[]{"PAUD", "TK A", "TK B"});
        cbWaliKelas = new JComboBox<>();
        cbNamaAnak = new JComboBox<>();
        lblInfoProfil = new JLabel("Profil: -");
        lblBintang = new JLabel("⭐ 0 Bintang");
        lblBintang.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));

        // Listener berjenjang
        cbKelompokUsia.addActionListener(e -> muatWaliKelas());
        cbWaliKelas.addActionListener(e -> muatDaftarSiswa());
        cbNamaAnak.addActionListener(e -> updateProfilAnak());

        filterPanel.add(new JLabel("Kelompok Usia:"));
        filterPanel.add(cbKelompokUsia);
        filterPanel.add(new JLabel("Wali Kelas:"));
        filterPanel.add(cbWaliKelas);
        filterPanel.add(new JLabel("Nama Anak:"));
        filterPanel.add(cbNamaAnak);
        filterPanel.add(lblBintang);
        filterPanel.add(lblInfoProfil);

        add(filterPanel, BorderLayout.SOUTH);
    }

    private void initMateriGrid() {
        panelKotakMateri = new JPanel(new GridLayout(0, 3, 15, 15));
        panelKotakMateri.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JScrollPane scrollPane = new JScrollPane(panelKotakMateri);
        add(scrollPane, BorderLayout.CENTER);
    }

    // Contoh penerapan POLIMORFISME pada antarmuka
    private void tampilkanInfoPengguna(Pengguna p) {
        if (p != null) {
            // Memanggil abstract method yang di-override di Guru / Siswa
            lblInfoProfil.setText("Profil: " + p.getRingkasanProfil());
        }
    }

    private void updateProfilAnak() {
        Siswa siswa = (Siswa) cbNamaAnak.getSelectedItem();
        if (siswa != null) {
            lblBintang.setText("⭐ " + siswa.getTotalBintang() + " Bintang");
            tampilkanInfoPengguna(siswa); // Polimorfisme: Siswa sebagai Pengguna
            muatKotakMateri(siswa);
        }
    }

    private void muatWaliKelas() {
        // TODO: Panggil GuruDAO.getByKelompok((String) cbKelompokUsia.getSelectedItem())
    }

    private void muatDaftarSiswa() {
        // TODO: Panggil SiswaDAO.getByGuru(guruTerpilih.getId())
    }

    private void muatKotakMateri(Siswa siswa) {
        panelKotakMateri.removeAll();
        // Contoh render 3 status visual kartu materi
        panelKotakMateri.add(buatKartuMateri("Warna & Bentuk", "TERBUKA", true, () -> {
            new QuizFrame(this, siswa, 1, "Warna & Bentuk").setVisible(true);
        }));
        panelKotakMateri.add(buatKartuMateri("Angka Dasar", "TERKUNCI", false, null));
        panelKotakMateri.add(buatKartuMateri("Hewan & Suara", "SUDAH SELESAI", false, null));

        panelKotakMateri.revalidate();
        panelKotakMateri.repaint();
    }

    private JPanel buatKartuMateri(String judul, String status, boolean bisaDiklik, Runnable aksi) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        card.setBackground(status.equals("TERBUKA") ? new Color(230, 245, 255)
                : status.equals("SUDAH SELESAI") ? new Color(225, 250, 225)
                : new Color(240, 240, 240));

        JLabel lblJudul = new JLabel(judul, SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton btnAksi = new JButton(status);
        btnAksi.setEnabled(bisaDiklik);
        if (bisaDiklik && aksi != null) {
            btnAksi.addActionListener(e -> aksi.run());
        }

        card.add(lblJudul, BorderLayout.CENTER);
        card.add(btnAksi, BorderLayout.SOUTH);
        return card;
    }

    private void bukaDialogLoginGuru() {
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        Object[] form = {"Username:", txtUser, "Password:", txtPass};

        int hasil = JOptionPane.showConfirmDialog(this, form, "Login Wali Kelas", JOptionPane.OK_CANCEL_OPTION);
        if (hasil == JOptionPane.OK_OPTION) {
            String user = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword()).trim();
            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // TODO: Validasi ke GuruDAO.login(user, pass)
            // Jika berhasil -> buka GuruPanelFrame(guruAktif)
        }
    }
}