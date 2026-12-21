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
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Set;

public class MainFrame extends JFrame {
    private JComboBox<String> cbKelompokUsia;
    private JComboBox<Guru> cbWaliKelas;
    private JComboBox<Siswa> cbNamaAnak;
    private JLabel lblInfoProfil;
    private JPanel panelKotakMateri;

    private final GuruDAO guruDAO = new GuruDAO();
    private final SiswaDAO siswaDAO = new SiswaDAO();
    private final MateriDAO materiDAO = new MateriDAO();
    private final SoalDAO soalDAO = new SoalDAO();
    private final RekapDAO rekapDAO = new RekapDAO();
    private boolean sedangMemuat = false;

    public MainFrame() {
        setTitle("HootiesNest — Belajar Sambil Bermain");
        setSize(980, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(buatHeader(), BorderLayout.NORTH);
        topContainer.add(buatFilterPanel(), BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        initMateriGrid();

        // Langsung isi dropdown saat aplikasi pertama kali dibuka
        muatWaliKelas();
    }

    private JPanel buatHeader() {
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
        return header;
    }

    private JPanel buatFilterPanel() {
        JPanel filterPanel = new JPanel(new BorderLayout(0, 4));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Pilih Konteks Belajar"));

        JPanel barisDropdown = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        cbKelompokUsia = new JComboBox<>(new String[]{"PAUD", "TK A", "TK B"});
        cbWaliKelas = new JComboBox<>();
        cbNamaAnak = new JComboBox<>();

        cbKelompokUsia.addActionListener(e -> {
            if (!sedangMemuat) muatWaliKelas();
        });
        cbWaliKelas.addActionListener(e -> {
            if (!sedangMemuat) muatDaftarSiswa();
        });
        cbNamaAnak.addActionListener(e -> {
            if (!sedangMemuat) updateProfilAnak();
        });

        barisDropdown.add(new JLabel("Kelompok Usia:"));
        barisDropdown.add(cbKelompokUsia);
        barisDropdown.add(new JLabel("Wali Kelas:"));
        barisDropdown.add(cbWaliKelas);
        barisDropdown.add(new JLabel("Nama Anak:"));
        barisDropdown.add(cbNamaAnak);

        JPanel barisInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        lblInfoProfil = new JLabel("Profil: -");
        lblInfoProfil.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblInfoProfil.setForeground(new Color(45, 85, 130));
        barisInfo.add(lblInfoProfil);

        filterPanel.add(barisDropdown, BorderLayout.NORTH);
        filterPanel.add(barisInfo, BorderLayout.SOUTH);
        return filterPanel;
    }

    private void initMateriGrid() {
        panelKotakMateri = new JPanel(new GridLayout(0, 3, 15, 15));
        panelKotakMateri.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panel penahan di NORTH agar kartu tidak melar memenuhi tinggi layar
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(panelKotakMateri, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void tampilkanInfoPengguna(Pengguna p) {
        if (p != null) {
            lblInfoProfil.setText("Profil Aktif: " + p.getRingkasanProfil());
        } else {
            lblInfoProfil.setText("Profil Aktif: -");
        }
    }

    public void refreshSetelahKuis() {
        updateProfilAnak();
    }

    private void updateProfilAnak() {
        Siswa siswa = (Siswa) cbNamaAnak.getSelectedItem();
        if (siswa != null) {
            tampilkanInfoPengguna(siswa);
            muatKotakMateri(siswa);
        } else {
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
        if (kelompok != null) {
            List<Guru> daftarGuru = guruDAO.ambilGuruByKelompok(kelompok);
            for (Guru g : daftarGuru) {
                cbWaliKelas.addItem(g);
            }
        }
        sedangMemuat = false;
        muatDaftarSiswa();
    }

    private void muatDaftarSiswa() {
        sedangMemuat = true;
        cbNamaAnak.removeAllItems();
        Guru guru = (Guru) cbWaliKelas.getSelectedItem();
        if (guru != null) {
            List<Siswa> daftarSiswa = siswaDAO.ambilByKelompokDanGuru(guru.getKelompok(), guru.getId());
            for (Siswa s : daftarSiswa) {
                cbNamaAnak.addItem(s);
            }
        }
        sedangMemuat = false;
        updateProfilAnak();
    }

    private void muatKotakMateri(Siswa siswa) {
        panelKotakMateri.removeAll();
        Guru guru = (Guru) cbWaliKelas.getSelectedItem();
        if (guru == null || siswa == null) return;

        List<MateriSoal> daftarMateri = materiDAO.tampilkanSemua().stream()
                .filter(m -> m.getIdGuru() == guru.getId()
                        && guru.getKelompok().equalsIgnoreCase(m.getKelompok()))
                .toList();

        if (daftarMateri.isEmpty()) {
            JLabel kosong = new JLabel("Belum ada kotak materi dari wali kelas ini.", SwingConstants.CENTER);
            panelKotakMateri.add(kosong);
        } else {
            Set<Integer> idSoalSelesai = rekapDAO.ambilIdSoalSudahDikerjakan(siswa.getKelompok(), siswa.getId());
            for (MateriSoal m : daftarMateri) {
                List<Soal> daftarSoalMateri = soalDAO.ambilByIdMateri(m.getIdMateri());
                int totalSoal = daftarSoalMateri.size();
                int selesai = 0;
                for (Soal s : daftarSoalMateri) {
                    if (idSoalSelesai.contains(s.getIdSoal())) {
                        selesai++;
                    }
                }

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

                String judulKartu = "<html><center><b>" + m.getKategori() + "</b><br>" + m.getJudulMateri()
                        + "<br><small>(" + totalSoal + " Soal)</small></center></html>";

                panelKotakMateri.add(buatKartuMateri(judulKartu, status, bisaDiklik,
                        () -> new QuizFrame(this, siswa, m.getIdMateri(), m.getJudulMateri()).setVisible(true)));
            }
        }

        panelKotakMateri.revalidate();
        panelKotakMateri.repaint();
    }

    private JPanel buatKartuMateri(String judul, String status, boolean bisaDiklik, Runnable aksi) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setPreferredSize(new Dimension(260, 150));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        card.setBackground(status.equals("TERBUKA") ? new Color(230, 245, 255)
                : status.equals("SUDAH SELESAI") ? new Color(225, 250, 225)
                : new Color(240, 240, 240));

        JLabel lblJudul = new JLabel(judul, SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton btnAksi = new JButton(status);
        btnAksi.setFocusPainted(false);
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
            Guru guruAktif = guruDAO.login(user, pass);
            if (guruAktif != null) {
                GuruPanelFrame panelGuru = new GuruPanelFrame(guruAktif);
                panelGuru.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        muatWaliKelas();
                    }
                });
                panelGuru.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Username atau password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}