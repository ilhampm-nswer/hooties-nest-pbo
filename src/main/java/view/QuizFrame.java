package view;

import dao.RekapDAO;
import dao.SiswaDAO;
import dao.SoalDAO;
import model.Siswa;
import model.Soal;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class QuizFrame extends JFrame {
    private final MainFrame parent;
    private final Siswa siswaAktif;
    private final int idMateri;
    private final List<Soal> daftarSoal;
    private int indexSoal = 0;

    private final SoalDAO soalDAO = new SoalDAO();
    private final SiswaDAO siswaDAO = new SiswaDAO();
    private final RekapDAO rekapDAO = new RekapDAO();

    private JLabel lblProgress;
    private JLabel lblPertanyaan;
    private final JButton[] btnOpsi = new JButton[4];
    private final String[] kodeOpsi = {"A", "B", "C", "D"};
    private final Color[] warnaOpsi = {
            new Color(225, 242, 255),
            new Color(255, 243, 215),
            new Color(230, 248, 232),
            new Color(243, 232, 255)
    };

    public QuizFrame(MainFrame parent, Siswa siswaAktif, int idMateri, String judulMateri) {
        this.parent = parent;
        this.siswaAktif = siswaAktif;
        this.idMateri = idMateri;
<<<<<<< HEAD
        this.daftarSoal = soalDAO.getByMateri(idMateri);
=======
        this.daftarSoal = soalDAO.ambilByIdMateri(idMateri);
>>>>>>> f5fbb921b37ddcb85c7749c0ddef36cbd4ff5783

        setTitle("Kuis: " + judulMateri + " — " + siswaAktif.getNama());
        setSize(700, 440);
        setResizable(false);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // Header pertanyaan
        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setBackground(new Color(245, 248, 252));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 228, 236)),
                new EmptyBorder(18, 24, 18, 24)
        ));

        lblProgress = new JLabel("Soal 1", SwingConstants.CENTER);
        lblProgress.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblProgress.setForeground(new Color(45, 110, 175));

        lblPertanyaan = new JLabel("Memuat soal...", SwingConstants.CENTER);
        lblPertanyaan.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblPertanyaan.setForeground(new Color(30, 45, 65));

        header.add(lblProgress, BorderLayout.NORTH);
        header.add(lblPertanyaan, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Grid 2x2 opsi jawaban A, B, C, D
        JPanel panelOpsi = new JPanel(new GridLayout(2, 2, 16, 16));
        panelOpsi.setBackground(Color.WHITE);
        panelOpsi.setBorder(new EmptyBorder(24, 28, 28, 28));

        for (int i = 0; i < 4; i++) {
            final int opsiIndex = i;
            btnOpsi[i] = new JButton("-");
            btnOpsi[i].setFont(new Font("Segoe UI", Font.BOLD, 16));
            btnOpsi[i].setBackground(warnaOpsi[i]);
            btnOpsi[i].setForeground(new Color(40, 50, 65));
            btnOpsi[i].setFocusPainted(false);
            btnOpsi[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnOpsi[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(190, 205, 220), 1),
                    new EmptyBorder(12, 14, 12, 14)
            ));
            btnOpsi[i].addActionListener(e -> periksaJawaban(btnOpsi[opsiIndex].getActionCommand()));
            panelOpsi.add(btnOpsi[i]);
        }
        add(panelOpsi, BorderLayout.CENTER);

        tampilkanSoal();
    }

    private void tampilkanSoal() {
        if (daftarSoal == null || indexSoal >= daftarSoal.size()) {
            JOptionPane.showMessageDialog(this,
                    "Kuis selesai! Semua bintang telah disimpan. ⭐",
                    "Hebat!", JOptionPane.INFORMATION_MESSAGE);
            if (parent != null) {
                parent.refreshSetelahKuis();
            }
            dispose();
            return;
        }

        Soal s = daftarSoal.get(indexSoal);
        lblProgress.setText("Pertanyaan " + (indexSoal + 1) + " dari " + daftarSoal.size());
        lblPertanyaan.setText("<html><center>" + s.getPertanyaan() + "</center></html>");

        String[] pilihan = {s.getPilihanA(), s.getPilihanB(), s.getPilihanC(), s.getPilihanD()};
        for (int i = 0; i < 4; i++) {
            btnOpsi[i].setText(kodeOpsi[i] + ".  " + pilihan[i]);
            btnOpsi[i].setActionCommand(pilihan[i]);
        }
    }

   private void periksaJawaban(String jawabanDipilih) {
        Soal s = daftarSoal.get(indexSoal);
        boolean benar = jawabanDipilih.equals(s.getJawabanBenar());
        int poin = s.getBobotBintang() > 0 ? s.getBobotBintang() : 1;
        int skorDidapat = benar ? poin : 0;

<<<<<<< HEAD
        rekapDAO.simpanRiwayat(siswaAktif.getId(), idMateri, s.getId(), jawabanDipilih, benar);
=======
        // Catat riwayat pengerjaan (benar maupun salah agar status SELESAI terdeteksi)
        rekapDAO.simpanRiwayat(siswaAktif.getId(), idMateri, siswaAktif.getKelompok(), s.getIdSoal(), skorDidapat);
>>>>>>> f5fbb921b37ddcb85c7749c0ddef36cbd4ff5783

        if (benar) {
            siswaAktif.setTotalBintang(siswaAktif.getTotalBintang() + poin);
            siswaDAO.tambahBintang(siswaAktif.getKelompok(), siswaAktif.getId(), poin);
            JOptionPane.showMessageDialog(this, "Benar! Kamu dapat +" + poin + " ⭐", "Hebat!", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Belum tepat. Jawaban yang benar: " + s.getJawabanBenar(),
                    "Coba Lagi!", JOptionPane.WARNING_MESSAGE);
        }

        indexSoal++;
        tampilkanSoal();
    }
}