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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainFrame extends JFrame {
    private JComboBox<String> cbKelompokUsia;
    private JComboBox<Guru> cbWaliKelas;
    private JComboBox<Siswa> cbNamaAnak;
    private JLabel lblBintang;
    private JLabel lblInfoProfil;
    private JPanel panelKategoriGrid;

    private final GuruDAO guruDAO = new GuruDAO();
    private final SiswaDAO siswaDAO = new SiswaDAO();
    private final MateriDAO materiDAO = new MateriDAO();
    private final SoalDAO soalDAO = new SoalDAO();
    private final RekapDAO rekapDAO = new RekapDAO();
    private final SimpleDateFormat fmtWaktu = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"));
    private boolean sedangMemuat = false;

    public MainFrame() {
        setTitle("Hootie's Nest — Belajar & Bermain Ceria (PAUD - TK A - TK B)");
        setSize(1120, 680);
        setMinimumSize(new Dimension(980, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 247, 250));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatAreaKategori(), BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);

        muatWaliKelas();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(new Color(62, 107, 118));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("Hootie's Nest");
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(Color.WHITE);

        JPanel kontrolPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kontrolPanel.setOpaque(false);

        cbKelompokUsia = new JComboBox<>(new String[]{"PAUD", "TK A", "TK B"});
        cbWaliKelas = new JComboBox<>();
        cbNamaAnak = new JComboBox<>();
        cbWaliKelas.setPreferredSize(new Dimension(210, 28));
        cbNamaAnak.setPreferredSize(new Dimension(150, 28));

        cbKelompokUsia.addActionListener(e -> {
            if (!sedangMemuat) muatWaliKelas();
        });
        cbWaliKelas.addActionListener(e -> {
            if (!sedangMemuat) muatDaftarSiswa();
        });
        cbNamaAnak.addActionListener(e -> {
            if (!sedangMemuat) updateProfilAnak();
        });

        lblBintang = new JLabel("Bintang: 0");
        lblBintang.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBintang.setForeground(new Color(255, 224, 130));
        lblBintang.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        JButton btnLoginGuru = new JButton("Mode Guru");
        btnLoginGuru.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLoginGuru.setBackground(new Color(242, 180, 65));
        btnLoginGuru.setForeground(new Color(35, 35, 35));
        btnLoginGuru.setFocusPainted(false);
        btnLoginGuru.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLoginGuru.addActionListener(e -> bukaDialogLoginGuru());

        kontrolPanel.add(buatLabelHeader("Kelompok:"));
        kontrolPanel.add(cbKelompokUsia);
        kontrolPanel.add(buatLabelHeader("Wali Kelas:"));
        kontrolPanel.add(cbWaliKelas);
        kontrolPanel.add(buatLabelHeader("Anak:"));
        kontrolPanel.add(cbNamaAnak);
        kontrolPanel.add(lblBintang);
        kontrolPanel.add(btnLoginGuru);

        header.add(title, BorderLayout.WEST);
        header.add(kontrolPanel, BorderLayout.EAST);
        return header;
    }

    private JLabel buatLabelHeader(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(235, 245, 247));
        return lbl;
    }

    private JPanel buatAreaKategori() {
        panelKategoriGrid = new JPanel(new GridLayout(1, 3, 18, 0));
        panelKategoriGrid.setBackground(new Color(245, 247, 250));
        panelKategoriGrid.setBorder(BorderFactory.createEmptyBorder(20, 20, 14, 20));
        return panelKategoriGrid;
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(238, 242, 246));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(215, 222, 228)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));

        lblInfoProfil = new JLabel("Profil Aktif: -");
        lblInfoProfil.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblInfoProfil.setForeground(new Color(55, 80, 95));

        JLabel lblPetunjuk = new JLabel("Pilih Kelompok Usia & Wali Kelas, lalu klik kotak materi berstatus TERBUKA untuk mulai belajar.");
        lblPetunjuk.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblPetunjuk.setForeground(new Color(95, 110, 120));

        footer.add(lblInfoProfil, BorderLayout.WEST);
        footer.add(lblPetunjuk, BorderLayout.EAST);
        return footer;
    }

    private String[][] getKategoriByKelompok(String kelompok) {
        if ("TK A".equalsIgnoreCase(kelompok)) {
            return new String[][]{
                    {"Berhitung Dasar", "Penjumlahan dan pengurangan sederhana"},
                    {"Huruf & Kata", "Mengenal huruf alfabet dan merangkai kata"},
                    {"Bentuk & Pola", "Mengamati bangun datar dan urutan pola"}
            };
        }
        if ("TK B".equalsIgnoreCase(kelompok)) {
            return new String[][]{
                    {"Numerasi Bertahap", "Latihan angka dan operasi hitung bertahap"},
                    {"Literasi & Cerita", "Membaca kalimat singkat dan memahami cerita"},
                    {"Logika & Sebab-Akibat", "Berpikir runtut dan menebak sebab-akibat"}
            };
        }
        return new String[][]{
                {"Warna & Bentuk", "Mengenal warna dasar dan bentuk sederhana"},
                {"Angka Dasar", "Berhitung ceria angka 1 sampai 5"},
                {"Hewan & Suara", "Menebak nama dan suara hewan"}
        };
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
            lblBintang.setText("Bintang: " + siswa.getTotalBintang());
            tampilkanInfoPengguna(siswa);
        } else {
            lblBintang.setText("Bintang: 0");
            tampilkanInfoPengguna(null);
        }
        muatKartuKategori(siswa);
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

    private void muatKartuKategori(Siswa siswa) {
        panelKategoriGrid.removeAll();
        String kelompok = (String) cbKelompokUsia.getSelectedItem();
        Guru guru = (Guru) cbWaliKelas.getSelectedItem();
        String[][] daftarKategori = getKategoriByKelompok(kelompok);

        List<MateriSoal> semuaMateriGuru = (guru == null) ? List.of()
                : materiDAO.tampilkanSemua().stream()
                .filter(m -> m.getIdGuru() == guru.getId()
                        && guru.getKelompok().equalsIgnoreCase(m.getKelompok()))
                .toList();

        Set<Integer> idSoalSelesai = (siswa == null) ? Set.of()
                : rekapDAO.ambilIdSoalSudahDikerjakan(siswa.getKelompok(), siswa.getId());

        for (String[] kat : daftarKategori) {
            String namaKategori = kat[0];
            String deskripsi = kat[1];
            List<MateriSoal> materiKategori = semuaMateriGuru.stream()
                    .filter(m -> namaKategori.equalsIgnoreCase(m.getKategori()))
                    .toList();
            panelKategoriGrid.add(buatKartuKategori(namaKategori, deskripsi, materiKategori, siswa, idSoalSelesai));
        }

        panelKategoriGrid.revalidate();
        panelKategoriGrid.repaint();
    }

    private JPanel buatKartuKategori(String namaKategori, String deskripsi,
                                     List<MateriSoal> daftarMateri, Siswa siswa,
                                     Set<Integer> idSoalSelesai) {
        JPanel kartu = new JPanel(new BorderLayout(0, 10));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(140, 175, 185), 1),
                BorderFactory.createEmptyBorder(16, 14, 14, 14)
        ));

        JPanel kepala = new JPanel();
        kepala.setOpaque(false);
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.Y_AXIS));

        JLabel lblNama = new JLabel(namaKategori);
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblNama.setForeground(new Color(40, 68, 78));
        lblNama.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblDesk = new JLabel("<html><center>" + deskripsi + "</center></html>", SwingConstants.CENTER);
        lblDesk.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDesk.setForeground(new Color(110, 120, 130));
        lblDesk.setAlignmentX(Component.CENTER_ALIGNMENT);

        kepala.add(lblNama);
        kepala.add(Box.createVerticalStrut(4));
        kepala.add(lblDesk);
        kartu.add(kepala, BorderLayout.NORTH);

        JPanel listKarcis = new JPanel();
        listKarcis.setLayout(new BoxLayout(listKarcis, BoxLayout.Y_AXIS));
        listKarcis.setBackground(new Color(250, 251, 252));
        listKarcis.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        if (siswa == null) {
            listKarcis.add(buatLabelKosong("Pilih nama anak terlebih dahulu."));
        } else if (daftarMateri.isEmpty()) {
            listKarcis.add(buatLabelKosong("Belum ada kotak materi untuk kategori ini."));
        } else {
            Timestamp sekarang = new Timestamp(System.currentTimeMillis());
            for (MateriSoal m : daftarMateri) {
                List<Soal> daftarSoalMateri = soalDAO.ambilByIdMateri(m.getIdMateri());
                int totalSoal = daftarSoalMateri.size();
                int selesai = 0;
                for (Soal s : daftarSoalMateri) {
                    if (idSoalSelesai.contains(s.getIdSoal())) {
                        selesai++;
                    }
                }

                boolean lewatBatas = m.getBatasWaktu() != null && m.getBatasWaktu().before(sekarang);
                String status;
                boolean bisaDiklik = false;

                if (m.isTerkunci()) {
                    status = "TERKUNCI";
                } else if (totalSoal > 0 && selesai >= totalSoal) {
                    status = "SUDAH SELESAI";
                } else if (lewatBatas) {
                    status = "TERKUNCI (WAKTU HABIS)";
                } else if (totalSoal == 0) {
                    status = "BELUM ADA SOAL";
                } else {
                    status = "TERBUKA";
                    bisaDiklik = true;
                }

                String infoWaktu = (m.getBatasWaktu() != null)
                        ? "Batas: " + fmtWaktu.format(m.getBatasWaktu())
                        : "Tanpa batas waktu";

                listKarcis.add(buatKarcisMateri(m.getJudulMateri(), status, totalSoal, infoWaktu, bisaDiklik,
                        () -> new QuizFrame(this, siswa, m.getIdMateri(), m.getJudulMateri()).setVisible(true)));
                listKarcis.add(Box.createVerticalStrut(8));
            }
        }

        JPanel penahanAtas = new JPanel(new BorderLayout());
        penahanAtas.setBackground(new Color(250, 251, 252));
        penahanAtas.add(listKarcis, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(penahanAtas,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Kotak Materi"));
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.getViewport().setBackground(new Color(250, 251, 252));

        kartu.add(scroll, BorderLayout.CENTER);
        return kartu;
    }

    private JLabel buatLabelKosong(String teks) {
        JLabel lbl = new JLabel("<html><center>" + teks + "</center></html>", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lbl.setForeground(new Color(140, 150, 160));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(20, 8, 20, 8));
        return lbl;
    }

    private JPanel buatKarcisMateri(String judulMateri, String status, int totalSoal,
                                    String infoWaktu, boolean bisaDiklik, Runnable aksi) {
        Color bg;
        Color border;
        Color teksStatus;

        if ("TERBUKA".equals(status)) {
            bg = new Color(235, 248, 241);
            border = new Color(78, 168, 122);
            teksStatus = new Color(25, 118, 70);
        } else if ("SUDAH SELESAI".equals(status)) {
            bg = new Color(234, 243, 252);
            border = new Color(96, 155, 215);
            teksStatus = new Color(30, 95, 165);
        } else if (status.startsWith("TERKUNCI")) {
            bg = new Color(252, 236, 236);
            border = new Color(214, 120, 120);
            teksStatus = new Color(175, 45, 45);
        } else {
            bg = new Color(242, 244, 247);
            border = new Color(185, 192, 200);
            teksStatus = new Color(100, 110, 120);
        }

        JPanel karcis = new JPanel(new BorderLayout(0, 6));
        karcis.setBackground(bg);
        karcis.setAlignmentX(Component.LEFT_ALIGNMENT);
        karcis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        karcis.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblJudul = new JLabel("<html><b>" + judulMateri + "</b></html>");
        lblJudul.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblJudul.setForeground(new Color(35, 45, 55));

        JLabel lblMeta = new JLabel("<html><b>" + status + "</b> (" + totalSoal + " soal) &bull; " + infoWaktu + "</html>");
        lblMeta.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMeta.setForeground(teksStatus);

        karcis.add(lblJudul, BorderLayout.CENTER);
        karcis.add(lblMeta, BorderLayout.SOUTH);

        if (bisaDiklik && aksi != null) {
            karcis.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            karcis.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    aksi.run();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    karcis.setBackground(new Color(220, 242, 230));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    karcis.setBackground(bg);
                }
            });
        }

        return karcis;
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