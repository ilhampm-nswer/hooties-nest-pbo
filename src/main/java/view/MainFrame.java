package view;

import dao.GuruDAO;
import dao.MateriDAO;
import dao.RekapDAO;
import dao.SiswaDAO;
import dao.SoalDAO;
import model.Guru;
import model.MateriSoal;
import model.Pengguna;
import model.Siswa;
import model.Soal;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Set;

public class MainFrame extends JFrame {
    private JComboBox<String> cbKelompokUsia;
    private JComboBox<Guru> cbWaliKelas;
    private JComboBox<Siswa> cbNamaAnak;
    private JLabel lblInfoProfil;
    private JLabel lblBintang;
    private JPanel panelKotakMateri;

    private final GuruDAO guruDAO = new GuruDAO();
    private final SiswaDAO siswaDAO = new SiswaDAO();
    private final MateriDAO materiDAO = new MateriDAO();
    private final SoalDAO soalDAO = new SoalDAO();
    private final RekapDAO rekapDAO = new RekapDAO();
<<<<<<< HEAD
    private final SoalDAO soalDAO = new SoalDAO();
=======
    private boolean sedangMemuat = false;
>>>>>>> f5fbb921b37ddcb85c7749c0ddef36cbd4ff5783

    public MainFrame() {
        setTitle("HootiesNest — Belajar Sambil Bermain");
        setSize(980, 660);
        setMinimumSize(new Dimension(820, 540));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(new Color(245, 248, 252));

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(buatHeader(), BorderLayout.NORTH);
        topContainer.add(buatFilterPanel(), BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        initMateriGrid();
        muatWaliKelas();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(45, 110, 175));
        header.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel title = new JLabel("🦉 HootiesNest — Mode Belajar Anak");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JButton btnLoginGuru = new JButton("Panel Wali Kelas");
        btnLoginGuru.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLoginGuru.setBackground(Color.WHITE);
        btnLoginGuru.setForeground(new Color(45, 110, 175));
        btnLoginGuru.setFocusPainted(false);
        btnLoginGuru.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLoginGuru.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnLoginGuru.addActionListener(e -> bukaDialogLoginGuru());

        header.add(title, BorderLayout.WEST);
        header.add(btnLoginGuru, BorderLayout.EAST);
        return header;
    }

    private JPanel buatFilterPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 228, 236)),
                new EmptyBorder(10, 20, 10, 20)
        ));

        // Baris 1: Dropdown pilihan konteks belajar
        JPanel rowDropdown = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        rowDropdown.setOpaque(false);

        cbKelompokUsia = new JComboBox<>(new String[]{"PAUD", "TK A", "TK B"});
        cbWaliKelas = new JComboBox<>();
        cbNamaAnak = new JComboBox<>();

        Dimension comboSize = new Dimension(170, 30);
        cbKelompokUsia.setPreferredSize(new Dimension(95, 30));
        cbWaliKelas.setPreferredSize(comboSize);
        cbNamaAnak.setPreferredSize(comboSize);

        cbKelompokUsia.addActionListener(e -> {
            if (!sedangMemuat) muatWaliKelas();
        });
        cbWaliKelas.addActionListener(e -> {
            if (!sedangMemuat) muatDaftarSiswa();
        });
        cbNamaAnak.addActionListener(e -> {
            if (!sedangMemuat) updateProfilAnak();
        });

        rowDropdown.add(new JLabel("Kelompok Usia:"));
        rowDropdown.add(cbKelompokUsia);
        rowDropdown.add(Box.createHorizontalStrut(6));
        rowDropdown.add(new JLabel("Wali Kelas:"));
        rowDropdown.add(cbWaliKelas);
        rowDropdown.add(Box.createHorizontalStrut(6));
        rowDropdown.add(new JLabel("Nama Anak:"));
        rowDropdown.add(cbNamaAnak);

        // Baris 2: Badge Bintang & Ringkasan Profil (Polimorfisme)
        JPanel rowInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        rowInfo.setOpaque(false);

        lblBintang = new JLabel("⭐ 0 Bintang");
        lblBintang.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        lblBintang.setForeground(new Color(180, 115, 0));
        lblBintang.setOpaque(true);
        lblBintang.setBackground(new Color(255, 245, 205));
        lblBintang.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(240, 205, 110), 1),
                new EmptyBorder(4, 10, 4, 10)
        ));

        lblInfoProfil = new JLabel("Profil: -");
        lblInfoProfil.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblInfoProfil.setForeground(new Color(70, 85, 100));

        rowInfo.add(lblBintang);
        rowInfo.add(lblInfoProfil);

        wrapper.add(rowDropdown, BorderLayout.NORTH);
        wrapper.add(rowInfo, BorderLayout.SOUTH);
        return wrapper;
    }

    private void initMateriGrid() {
        panelKotakMateri = new JPanel(new GridLayout(0, 3, 18, 18));
        panelKotakMateri.setOpaque(false);

        // Pembungkus NORTH agar kartu tidak melar tinggi ke bawah saat jumlahnya sedikit
        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.setBackground(new Color(245, 248, 252));
        northWrapper.setBorder(new EmptyBorder(20, 22, 20, 22));
        northWrapper.add(panelKotakMateri, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(northWrapper);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void tampilkanInfoPengguna(Pengguna p) {
        if (p != null) {
            lblInfoProfil.setText("Profil: " + p.getRingkasanProfil());
        } else {
            lblInfoProfil.setText("Profil: -");
        }
    }

    public void refreshSetelahKuis() {
        updateProfilAnak();
    }

    private void updateProfilAnak() {
        Siswa siswa = (Siswa) cbNamaAnak.getSelectedItem();
        if (siswa != null) {
            lblBintang.setText("⭐ " + siswa.getTotalBintang() + " Bintang");
            tampilkanInfoPengguna(siswa);
            muatKotakMateri(siswa);
        } else {
            lblBintang.setText("⭐ 0 Bintang");
            tampilkanInfoPengguna(null);
            panelKotakMateri.removeAll();
            panelKotakMateri.revalidate();
            panelKotakMateri.repaint();
        }
    }

    private void muatWaliKelas() {
        sedangMemuat = true;
        cbWaliKelas.removeAllItems();
        String kelompok = (String) cbKelompokUsia.getSelectedItem();
<<<<<<< HEAD
        if (kelompok == null) return;

        List<Guru> daftarGuru = guruDAO.getByKelompok(kelompok);
        for (Guru g : daftarGuru) {
            cbWaliKelas.addItem(g);
=======
        if (kelompok != null) {
            List<Guru> daftarGuru = guruDAO.ambilGuruByKelompok(kelompok);
            for (Guru g : daftarGuru) {
                cbWaliKelas.addItem(g);
            }
>>>>>>> f5fbb921b37ddcb85c7749c0ddef36cbd4ff5783
        }
        sedangMemuat = false;
        muatDaftarSiswa();
    }

    private void muatDaftarSiswa() {
        sedangMemuat = true;
        cbNamaAnak.removeAllItems();
        Guru guru = (Guru) cbWaliKelas.getSelectedItem();
<<<<<<< HEAD
        if (guru == null) return;

        List<Siswa> daftarSiswa = siswaDAO.getByGuru(guru.getId());
        for (Siswa s : daftarSiswa) {
            cbNamaAnak.addItem(s);
=======
        if (guru != null) {
            List<Siswa> daftarSiswa = siswaDAO.ambilByKelompokDanGuru(guru.getKelompok(), guru.getId());
            for (Siswa s : daftarSiswa) {
                cbNamaAnak.addItem(s);
            }
>>>>>>> f5fbb921b37ddcb85c7749c0ddef36cbd4ff5783
        }
        sedangMemuat = false;
        updateProfilAnak();
    }

    private void muatKotakMateri(Siswa siswa) {
        panelKotakMateri.removeAll();
        Guru guru = (Guru) cbWaliKelas.getSelectedItem();
        if (guru == null || siswa == null) return;

<<<<<<< HEAD
        List<MateriSoal> daftarMateri = materiDAO.getByGuru(guru.getId());
=======
        List<MateriSoal> daftarMateri = materiDAO.tampilkanSemua().stream()
                .filter(m -> m.getIdGuru() == guru.getId() && guru.getKelompok().equalsIgnoreCase(m.getKelompok()))
                .toList();

>>>>>>> f5fbb921b37ddcb85c7749c0ddef36cbd4ff5783
        if (daftarMateri.isEmpty()) {
            JLabel kosong = new JLabel("Belum ada kotak materi dari wali kelas ini.", SwingConstants.CENTER);
            kosong.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            kosong.setForeground(Color.GRAY);
            panelKotakMateri.add(kosong);
        } else {
            Set<Integer> idSoalSelesai = rekapDAO.ambilIdSoalSudahDikerjakan(siswa.getKelompok(), siswa.getId());
            for (MateriSoal m : daftarMateri) {
<<<<<<< HEAD
                int totalSoal = soalDAO.getByMateri(m.getId()).size();
                int selesai = rekapDAO.hitungSudahDikerjakan(siswa.getId(), m.getId());
=======
                List<Soal> daftarSoalMateri = soalDAO.ambilByIdMateri(m.getIdMateri());
                int totalSoal = daftarSoalMateri.size();
                int selesai = 0;
                for (Soal s : daftarSoalMateri) {
                    if (idSoalSelesai.contains(s.getIdSoal())) {
                        selesai++;
                    }
                }
>>>>>>> f5fbb921b37ddcb85c7749c0ddef36cbd4ff5783

                String status;
                boolean bisaDiklik = false;
                if (m.isTerkunci()) {
                    status = "TERKUNCI";
                } else if (totalSoal > 0 && selesai >= totalSoal) {
                    status = "SUDAH SELESAI";
                } else {
                    status = "TERBUKA";
                    bisaDiklik = totalSoal > 0;
                }

<<<<<<< HEAD
                panelKotakMateri.add(buatKartuMateri(
                        m.getKategori(), m.getJudul(), totalSoal, status, bisaDiklik,
                        () -> new QuizFrame(this, siswa, m.getId(), m.getJudul()).setVisible(true)
                ));
=======
                String judulKartu = "<html><center><b>" + m.getKategori() + "</b><br>" + m.getJudulMateri()
                        + "<br><small>(" + totalSoal + " Soal)</small></center></html>";

                panelKotakMateri.add(buatKartuMateri(judulKartu, status, bisaDiklik,
                        () -> new QuizFrame(this, siswa, m.getIdMateri(), m.getJudulMateri()).setVisible(true)));
>>>>>>> f5fbb921b37ddcb85c7749c0ddef36cbd4ff5783
            }
        }

        panelKotakMateri.revalidate();
        panelKotakMateri.repaint();
    }

    private JPanel buatKartuMateri(String kategori, String judul, int totalSoal, String status, boolean bisaDiklik, Runnable aksi) {
        Color bgCard;
        Color borderCard;
        Color btnColor;

        switch (status) {
            case "TERBUKA" -> {
                bgCard = new Color(235, 246, 255);
                borderCard = new Color(100, 165, 225);
                btnColor = new Color(45, 110, 175);
            }
            case "SUDAH SELESAI" -> {
                bgCard = new Color(232, 248, 236);
                borderCard = new Color(110, 190, 130);
                btnColor = new Color(60, 145, 80);
            }
            default -> {
                bgCard = new Color(240, 242, 245);
                borderCard = new Color(195, 200, 208);
                btnColor = new Color(150, 155, 165);
            }
        }

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(280, 175));
        card.setBackground(bgCard);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderCard, 1),
                new EmptyBorder(16, 16, 14, 16)
        ));

        JPanel isiTengah = new JPanel();
        isiTengah.setLayout(new BoxLayout(isiTengah, BoxLayout.Y_AXIS));
        isiTengah.setOpaque(false);

        JLabel lblKat = new JLabel(kategori, SwingConstants.CENTER);
        lblKat.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblKat.setForeground(new Color(30, 45, 65));
        lblKat.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblJudul = new JLabel("<html><center>" + judul + "</center></html>", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblJudul.setForeground(new Color(65, 80, 95));
        lblJudul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblJumlah = new JLabel(totalSoal + " Soal", SwingConstants.CENTER);
        lblJumlah.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblJumlah.setForeground(new Color(110, 125, 140));
        lblJumlah.setAlignmentX(Component.CENTER_ALIGNMENT);

        isiTengah.add(Box.createVerticalGlue());
        isiTengah.add(lblKat);
        isiTengah.add(Box.createVerticalStrut(6));
        isiTengah.add(lblJudul);
        isiTengah.add(Box.createVerticalStrut(8));
        isiTengah.add(lblJumlah);
        isiTengah.add(Box.createVerticalGlue());

        JButton btnAksi = new JButton(status);
        btnAksi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAksi.setBackground(btnColor);
        btnAksi.setForeground(Color.WHITE);
        btnAksi.setFocusPainted(false);
        btnAksi.setEnabled(bisaDiklik);
        btnAksi.setBorder(new EmptyBorder(8, 12, 8, 12));
        if (bisaDiklik && aksi != null) {
            btnAksi.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnAksi.addActionListener(e -> aksi.run());
        }

        card.add(isiTengah, BorderLayout.CENTER);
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
            Guru guruAktif = guruDAO.login(user, pass);
            if (guruAktif != null) {
                new GuruPanelFrame(guruAktif).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Username atau password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}