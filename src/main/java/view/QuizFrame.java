package view;

import dao.RekapDAO;
import dao.SiswaDAO;
import dao.SoalDAO;
import model.Siswa;
import model.Soal;

import javax.swing.*;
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

    private JLabel lblPertanyaan;
    private JButton[] btnOpsi = new JButton[4];

    public QuizFrame(MainFrame parent, Siswa siswaAktif, int idMateri, String judulMateri) {
        this.parent = parent;
        this.siswaAktif = siswaAktif;
        this.idMateri = idMateri;
        this.daftarSoal = soalDAO.ambilByIdMateri(idMateri);

        setTitle("Kuis: " + judulMateri + " — " + siswaAktif.getNama());
        setSize(680, 440);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(15, 15));

        lblPertanyaan = new JLabel("Memuat soal...", SwingConstants.CENTER);
        lblPertanyaan.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPertanyaan.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        lblPertanyaan.setFocusable(true);
        add(lblPertanyaan, BorderLayout.NORTH);

        JPanel panelOpsi = new JPanel(new GridLayout(2, 2, 12, 12));
        panelOpsi.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        for (int i = 0; i < 4; i++) {
            final int opsiIndex = i;
            btnOpsi[i] = new JButton("-");
            btnOpsi[i].setFont(new Font("Segoe UI", Font.PLAIN, 15));
            btnOpsi[i].setFocusPainted(false);
            btnOpsi[i].addActionListener(e -> periksaJawaban(btnOpsi[opsiIndex].getText()));
            panelOpsi.add(btnOpsi[i]);
        }
        add(panelOpsi, BorderLayout.CENTER);

        tampilkanSoal();
    }

    private void tampilkanSoal() {
        if (daftarSoal == null || indexSoal >= daftarSoal.size()) {
            JOptionPane.showMessageDialog(this,
                    "Kuis selesai! Semua bintang telah disimpan.",
                    "Hebat!", JOptionPane.INFORMATION_MESSAGE);
            if (parent != null) {
                parent.refreshSetelahKuis();
            }
            dispose();
            return;
        }
        Soal s = daftarSoal.get(indexSoal);
        lblPertanyaan.setText("<html><center>(" + (indexSoal + 1) + "/" + daftarSoal.size() + ") "
                + s.getPertanyaan() + "</center></html>");
        btnOpsi[0].setText(s.getPilihanA());
        btnOpsi[1].setText(s.getPilihanB());
        btnOpsi[2].setText(s.getPilihanC());
        btnOpsi[3].setText(s.getPilihanD());

        // Pindahkan fokus ke label pertanyaan agar tombol opsi A tidak tampak terpilih otomatis
        SwingUtilities.invokeLater(() -> lblPertanyaan.requestFocusInWindow());
    }

    private void periksaJawaban(String jawabanDipilih) {
        Soal s = daftarSoal.get(indexSoal);
        boolean benar = jawabanDipilih.equals(s.getJawabanBenar());
        int poin = s.getBobotBintang() > 0 ? s.getBobotBintang() : 1;
        int skorDidapat = benar ? poin : 0;

        // Catat riwayat pengerjaan (benar maupun salah agar status SELESAI terdeteksi)
        rekapDAO.simpanRiwayat(siswaAktif.getId(), idMateri, siswaAktif.getKelompok(), s.getIdSoal(), skorDidapat);

        if (benar) {
            siswaAktif.setTotalBintang(siswaAktif.getTotalBintang() + poin);
            siswaDAO.tambahBintang(siswaAktif.getKelompok(), siswaAktif.getId(), poin);
            JOptionPane.showMessageDialog(this,
                    "Benar! Kamu dapat +" + poin + " Bintang!",
                    "Hebat!", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Belum tepat. Jawaban yang benar: " + s.getJawabanBenar(),
                    "Coba Lagi!", JOptionPane.WARNING_MESSAGE);
        }

        indexSoal++;
        tampilkanSoal();
    }
}