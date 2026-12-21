package view;

import model.Siswa;
import model.Soal;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class QuizFrame extends JFrame {
    private final MainFrame parent;
    private final Siswa siswaAktif;
    private final int idMateri;
    private List<Soal> daftarSoal;
    private int indexSoal = 0;

    private JLabel lblPertanyaan;
    private JButton[] btnOpsi = new JButton[4];

    public QuizFrame(MainFrame parent, Siswa siswaAktif, int idMateri, String judulMateri) {
        this.parent = parent;
        this.siswaAktif = siswaAktif;
        this.idMateri = idMateri;

        setTitle("Kuis: " + judulMateri + " — " + siswaAktif.getNama());
        setSize(650, 420);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(15, 15));

        lblPertanyaan = new JLabel("Memuat soal...", SwingConstants.CENTER);
        lblPertanyaan.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPertanyaan.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        add(lblPertanyaan, BorderLayout.NORTH);

        JPanel panelOpsi = new JPanel(new GridLayout(2, 2, 12, 12));
        panelOpsi.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        for (int i = 0; i < 4; i++) {
            final int opsiIndex = i;
            btnOpsi[i] = new JButton("-");
            btnOpsi[i].setFont(new Font("Segoe UI", Font.PLAIN, 15));
            btnOpsi[i].addActionListener(e -> periksaJawaban(btnOpsi[opsiIndex].getText()));
            panelOpsi.add(btnOpsi[i]);
        }
        add(panelOpsi, BorderLayout.CENTER);

        // TODO: Isi daftarSoal dari SoalDAO.getByMateri(idMateri)
        tampilkanSoal();
    }

    private void tampilkanSoal() {
        if (daftarSoal == null || indexSoal >= daftarSoal.size()) {
            JOptionPane.showMessageDialog(this, "Kuis selesai! Semua bintang telah disimpan. ⭐", "Hebat!", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            return;
        }
        Soal s = daftarSoal.get(indexSoal);
        lblPertanyaan.setText("<html><center>" + s.getPertanyaan() + "</center></html>");
        btnOpsi[0].setText(s.getPilihanA());
        btnOpsi[1].setText(s.getPilihanB());
        btnOpsi[2].setText(s.getPilihanC());
        btnOpsi[3].setText(s.getPilihanD());
    }

    private void periksaJawaban(String jawabanDipilih) {
        Soal s = daftarSoal.get(indexSoal);
        boolean benar = jawabanDipilih.equals(s.getJawabanBenar());
        if (benar) {
            JOptionPane.showMessageDialog(this, "Benar! Kamu dapat +1 ⭐", "Hebat!", JOptionPane.INFORMATION_MESSAGE);
            // TODO: Tambah bintang ke DB via SiswaDAO & catat ke riwayat_belajar
        } else {
            JOptionPane.showMessageDialog(this, "Belum tepat. Jawaban yang benar: " + s.getJawabanBenar(), "Coba Lagi!", JOptionPane.WARNING_MESSAGE);
        }

        indexSoal++;
        tampilkanSoal();
    }
}