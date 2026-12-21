package view;

import dao.GuruDAO;
import dao.MateriDAO;
import dao.RekapDAO;
import dao.SiswaDAO;
import dao.SoalDAO;
import model.Guru;
import model.MateriSoal;
import model.Pengguna;
import model.RekapBelajar;
import model.Siswa;
import model.Soal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class GuruPanelFrame extends JFrame {
    private final Guru guruAktif;

    private final GuruDAO guruDAO = new GuruDAO();
    private final SiswaDAO siswaDAO = new SiswaDAO();
    private final MateriDAO materiDAO = new MateriDAO();
    private final SoalDAO soalDAO = new SoalDAO();
    private final RekapDAO rekapDAO = new RekapDAO();

    private JLabel lblHeader;

    // Komponen Tab Siswa
    private DefaultTableModel modelSiswa;
    private JTable tabelSiswa;
    private JTextField txtNamaSiswa, txtUsiaSiswa;

    // Komponen Tab Materi & Soal
    private DefaultTableModel modelMateri, modelSoal;
    private JTable tabelMateri, tabelSoal;
    private JTextField txtKategori, txtJudulMateri, txtBatasWaktu;
    private JCheckBox chkTerkunci;
    private JTextField txtPertanyaan, txtOpsiA, txtOpsiB, txtOpsiC, txtOpsiD;
    private JComboBox<String> cbKunci;

    // Komponen Tab Rekap
    private DefaultTableModel modelRekap;
    private JTable tabelRekap;
    private JTextField txtCariSiswa;

    // Komponen Tab Kunci Jawaban
    private DefaultTableModel modelKunci;

    public GuruPanelFrame(Guru guruAktif) {
        this.guruAktif = guruAktif;

        setTitle("Panel Wali Kelas — " + guruAktif.getNama());
        setSize(1040, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Polimorfisme dari abstract class Pengguna
        Pengguna p = guruAktif;
        lblHeader = new JLabel("  " + p.getRingkasanProfil());
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblHeader, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Kelola Siswa", buatPanelSiswa());
        tabs.addTab("Kotak Materi & Bank Soal", buatPanelMateriDanSoal());
        tabs.addTab("Rekap & Ekspor CSV/ZIP", buatPanelRekap());
        tabs.addTab("Rekap Kunci Jawaban", buatPanelKunciJawaban());
        tabs.addTab("Profil & Akun Guru", buatPanelProfilGuru());

        add(tabs, BorderLayout.CENTER);
    }

    // ==================== TAB 1: KELOLA SISWA ====================
    private JPanel buatPanelSiswa() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtNamaSiswa = new JTextField(18);
        txtUsiaSiswa = new JTextField(4);
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");

        form.add(new JLabel("Nama Siswa:"));
        form.add(txtNamaSiswa);
        form.add(new JLabel("Usia (2-7):"));
        form.add(txtUsiaSiswa);
        form.add(btnTambah);
        form.add(btnUbah);
        form.add(btnHapus);

        modelSiswa = new DefaultTableModel(new String[]{"ID", "Nama Siswa", "Usia", "Total Bintang"}, 0);
        tabelSiswa = new JTable(modelSiswa);
        muatTabelSiswa();

        tabelSiswa.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelSiswa.getSelectedRow();
            if (row >= 0) {
                txtNamaSiswa.setText(String.valueOf(modelSiswa.getValueAt(row, 1)));
                txtUsiaSiswa.setText(String.valueOf(modelSiswa.getValueAt(row, 2)));
            }
        });

        btnTambah.addActionListener(e -> {
            try {
                String nama = txtNamaSiswa.getText().trim();
                int usia = Integer.parseInt(txtUsiaSiswa.getText().trim());
                Siswa s = new Siswa();
                s.setIdGuru(guruAktif.getId());
                s.setNama(nama);
                s.setUsia(usia);
                s.setKelompok(guruAktif.getKelompok());
                s.setTotalBintang(0);
                siswaDAO.tambah(s);
                txtNamaSiswa.setText("");
                txtUsiaSiswa.setText("");
                muatTabelSiswa();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Usia harus berupa angka (2 sampai 7).", "Validasi", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnUbah.addActionListener(e -> {
            int row = tabelSiswa.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih siswa yang ingin diubah terlebih dahulu.");
                return;
            }
            try {
                int id = (int) modelSiswa.getValueAt(row, 0);
                int bintang = (int) modelSiswa.getValueAt(row, 3);
                String nama = txtNamaSiswa.getText().trim();
                int usia = Integer.parseInt(txtUsiaSiswa.getText().trim());
                Siswa s = new Siswa(id, guruAktif.getId(), nama, usia, guruAktif.getKelompok(), bintang);
                siswaDAO.ubah(s);
                muatTabelSiswa();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Usia harus berupa angka (2 sampai 7).", "Validasi", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHapus.addActionListener(e -> {
            int row = tabelSiswa.getSelectedRow();
            if (row < 0) return;
            int id = (int) modelSiswa.getValueAt(row, 0);
            siswaDAO.hapusByKelompokDanGuru(guruAktif.getKelompok(), id, guruAktif.getId());
            muatTabelSiswa();
            muatTabelRekap(txtCariSiswa != null ? txtCariSiswa.getText().trim() : "");
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelSiswa), BorderLayout.CENTER);
        return panel;
    }

    private void muatTabelSiswa() {
        modelSiswa.setRowCount(0);
        for (Siswa s : siswaDAO.ambilByKelompokDanGuru(guruAktif.getKelompok(), guruAktif.getId())) {
            modelSiswa.addRow(new Object[]{s.getId(), s.getNama(), s.getUsia(), s.getTotalBintang()});
        }
    }

    // ==================== TAB 2: KOTAK MATERI & BANK SOAL ====================
    private List<MateriSoal> ambilMateriGuru() {
        return materiDAO.tampilkanSemua().stream()
                .filter(m -> m.getIdGuru() == guruAktif.getId()
                        && guruAktif.getKelompok().equalsIgnoreCase(m.getKelompok()))
                .toList();
    }

    private Timestamp parseBatasWaktu(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        String norm = teks.trim();
        if (norm.length() == 10) {
            norm = norm + " 23:59:59";
        } else if (norm.length() == 16) {
            norm = norm + ":00";
        }
        return Timestamp.valueOf(norm);
    }

    private JPanel buatPanelMateriDanSoal() {
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setDividerLocation(260);

        // Atas: CRUD Kotak Materi
        JPanel panelMateri = new JPanel(new BorderLayout(5, 5));
        panelMateri.setBorder(BorderFactory.createTitledBorder("Kotak Materi (Format Batas Waktu: yyyy-MM-dd HH:mm:ss, opsional)"));

        JPanel formM = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtKategori = new JTextField(10);
        txtJudulMateri = new JTextField(13);
        txtBatasWaktu = new JTextField(14);
        chkTerkunci = new JCheckBox("Terkunci");
        JButton btnSimpanM = new JButton("Tambah Materi");
        JButton btnUbahM = new JButton("Ubah Materi");
        JButton btnHapusM = new JButton("Hapus Materi");

        formM.add(new JLabel("Kategori:")); formM.add(txtKategori);
        formM.add(new JLabel("Judul:")); formM.add(txtJudulMateri);
        formM.add(new JLabel("Batas Waktu:")); formM.add(txtBatasWaktu);
        formM.add(chkTerkunci);
        formM.add(btnSimpanM);
        formM.add(btnUbahM);
        formM.add(btnHapusM);

        modelMateri = new DefaultTableModel(new String[]{"ID", "Kategori", "Judul", "Status", "Batas Waktu"}, 0);
        tabelMateri = new JTable(modelMateri);
        muatTabelMateri();

        btnSimpanM.addActionListener(e -> {
            String kat = txtKategori.getText().trim();
            String jdl = txtJudulMateri.getText().trim();
            if (kat.isEmpty() || jdl.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Kategori dan Judul wajib diisi!");
                return;
            }
            try {
                MateriSoal m = new MateriSoal();
                m.setIdGuru(guruAktif.getId());
                m.setKelompok(guruAktif.getKelompok());
                m.setKategori(kat);
                m.setJudulMateri(jdl);
                m.setStatusKunci(chkTerkunci.isSelected() ? "TERKUNCI" : "TERBUKA");
                m.setBatasWaktu(parseBatasWaktu(txtBatasWaktu.getText()));
                materiDAO.tambah(m);
                muatTabelMateri();
                muatTabelKunciJawaban();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this,
                        "Input tidak valid (cek format batas waktu yyyy-MM-dd HH:mm:ss): " + ex.getMessage(),
                        "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnUbahM.addActionListener(e -> {
            int row = tabelMateri.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih kotak materi yang ingin diubah terlebih dahulu.");
                return;
            }
            try {
                int idMateri = (int) modelMateri.getValueAt(row, 0);
                String jdl = txtJudulMateri.getText().trim();
                if (jdl.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Judul materi tidak boleh kosong!");
                    return;
                }
                String statusKunci = chkTerkunci.isSelected() ? "TERKUNCI" : "TERBUKA";
                Timestamp batas = parseBatasWaktu(txtBatasWaktu.getText());
                materiDAO.ubahPengaturanMateri(idMateri, guruAktif.getId(), jdl, statusKunci, batas);
                muatTabelMateri();
                muatTabelKunciJawaban();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this,
                        "Format batas waktu harus yyyy-MM-dd HH:mm:ss (atau kosongkan).",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHapusM.addActionListener(e -> {
            int row = tabelMateri.getSelectedRow();
            if (row < 0) return;
            materiDAO.hapusMateri((int) modelMateri.getValueAt(row, 0), guruAktif.getId());
            muatTabelMateri();
            muatTabelSoal();
            muatTabelKunciJawaban();
        });

        tabelMateri.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelMateri.getSelectedRow();
            if (row >= 0) {
                txtKategori.setText(String.valueOf(modelMateri.getValueAt(row, 1)));
                txtJudulMateri.setText(String.valueOf(modelMateri.getValueAt(row, 2)));
                chkTerkunci.setSelected("TERKUNCI".equals(String.valueOf(modelMateri.getValueAt(row, 3))));
                Object bw = modelMateri.getValueAt(row, 4);
                txtBatasWaktu.setText(bw != null ? bw.toString() : "");
            }
            muatTabelSoal();
        });

        panelMateri.add(formM, BorderLayout.NORTH);
        panelMateri.add(new JScrollPane(tabelMateri), BorderLayout.CENTER);

        // Bawah: CRUD Bank Soal
        JPanel panelSoal = new JPanel(new BorderLayout(5, 5));
        panelSoal.setBorder(BorderFactory.createTitledBorder("Bank Soal (Pilih Kotak Materi di atas)"));

        JPanel formS = new JPanel(new GridLayout(3, 4, 6, 6));
        txtPertanyaan = new JTextField();
        txtOpsiA = new JTextField(); txtOpsiB = new JTextField();
        txtOpsiC = new JTextField(); txtOpsiD = new JTextField();
        cbKunci = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        JButton btnSimpanS = new JButton("Simpan Soal");
        JButton btnHapusS = new JButton("Hapus Soal");

        formS.add(new JLabel("Pertanyaan:")); formS.add(txtPertanyaan);
        formS.add(new JLabel("Opsi A:")); formS.add(txtOpsiA);
        formS.add(new JLabel("Opsi B:")); formS.add(txtOpsiB);
        formS.add(new JLabel("Opsi C:")); formS.add(txtOpsiC);
        formS.add(new JLabel("Opsi D:")); formS.add(txtOpsiD);
        formS.add(new JLabel("Kunci:")); formS.add(cbKunci);
        formS.add(btnSimpanS); formS.add(btnHapusS);

        modelSoal = new DefaultTableModel(new String[]{"ID", "Pertanyaan", "A", "B", "C", "D", "Kunci"}, 0);
        tabelSoal = new JTable(modelSoal);

        btnSimpanS.addActionListener(e -> validasiDanSimpanSoal());
        btnHapusS.addActionListener(e -> {
            int row = tabelSoal.getSelectedRow();
            if (row < 0) return;
            soalDAO.hapus((int) modelSoal.getValueAt(row, 0), guruAktif.getId());
            muatTabelSoal();
            muatTabelKunciJawaban();
        });

        panelSoal.add(formS, BorderLayout.NORTH);
        panelSoal.add(new JScrollPane(tabelSoal), BorderLayout.CENTER);

        split.setTopComponent(panelMateri);
        split.setBottomComponent(panelSoal);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(split, BorderLayout.CENTER);
        return wrap;
    }

    private void muatTabelMateri() {
        modelMateri.setRowCount(0);
        for (MateriSoal m : ambilMateriGuru()) {
            modelMateri.addRow(new Object[]{
                    m.getIdMateri(),
                    m.getKategori(),
                    m.getJudulMateri(),
                    m.isTerkunci() ? "TERKUNCI" : "TERBUKA",
                    m.getBatasWaktu() != null ? m.getBatasWaktu().toString() : ""
            });
        }
    }

    private void muatTabelSoal() {
        modelSoal.setRowCount(0);
        int row = tabelMateri.getSelectedRow();
        if (row < 0) return;
        int idMateri = (int) modelMateri.getValueAt(row, 0);
        for (Soal s : soalDAO.ambilByIdMateri(idMateri)) {
            modelSoal.addRow(new Object[]{
                    s.getIdSoal(), s.getPertanyaan(),
                    s.getPilihanA(), s.getPilihanB(), s.getPilihanC(), s.getPilihanD(),
                    s.getJawabanBenar()
            });
        }
    }

    private void validasiDanSimpanSoal() {
        int rowM = tabelMateri.getSelectedRow();
        if (rowM < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kotak materi terlebih dahulu!");
            return;
        }
        String tanya = txtPertanyaan.getText().trim();
        String a = txtOpsiA.getText().trim();
        String b = txtOpsiB.getText().trim();
        String c = txtOpsiC.getText().trim();
        String d = txtOpsiD.getText().trim();

        if (tanya.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom soal dan opsi A–D wajib diisi!");
            return;
        }

        String pilihKunci = (String) cbKunci.getSelectedItem();
        String teksKunci = switch (pilihKunci) {
            case "A" -> a;
            case "B" -> b;
            case "C" -> c;
            default -> d;
        };

        try {
            Soal s = new Soal();
            s.setIdGuru(guruAktif.getId());
            s.setIdMateri((int) modelMateri.getValueAt(rowM, 0));
            s.setKelompok(guruAktif.getKelompok());
            s.setKategori(String.valueOf(modelMateri.getValueAt(rowM, 1)));
            s.setPertanyaan(tanya);
            s.setPilihanA(a);
            s.setPilihanB(b);
            s.setPilihanC(c);
            s.setPilihanD(d);
            s.setJawabanBenar(teksKunci);
            s.setBobotBintang(1);
            soalDAO.tambah(s);
            muatTabelSoal();
            muatTabelKunciJawaban();
            txtPertanyaan.setText(""); txtOpsiA.setText(""); txtOpsiB.setText("");
            txtOpsiC.setText(""); txtOpsiD.setText("");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== TAB 3: REKAP & EKSPOR CSV/ZIP ====================
    private JPanel buatPanelRekap() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtCariSiswa = new JTextField(15);
        JButton btnCari = new JButton("Cari");
        JButton btnUlang = new JButton("Izinkan Mengerjakan Ulang");
        JButton btnCsvIndividu = new JButton("Ekspor CSV Individu");
        JButton btnZipSemua = new JButton("Ekspor ZIP Semua Rapor");
        JButton btnCsvKelas = new JButton("Ekspor CSV Kelas");

        atas.add(new JLabel("Cari Nama:")); atas.add(txtCariSiswa);
        atas.add(btnCari); atas.add(btnUlang);
        atas.add(btnCsvIndividu); atas.add(btnZipSemua); atas.add(btnCsvKelas);

        modelRekap = new DefaultTableModel(new String[]{"ID Siswa", "Nama", "Kategori", "Materi", "Skor", "Status"}, 0);
        tabelRekap = new JTable(modelRekap);
        muatTabelRekap("");

        btnCari.addActionListener(e -> muatTabelRekap(txtCariSiswa.getText().trim()));
        btnUlang.addActionListener(e -> {
            int row = tabelRekap.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih salah satu baris rekap siswa terlebih dahulu.");
                return;
            }
            int idSiswa = (int) modelRekap.getValueAt(row, 0);
            String kategori = String.valueOf(modelRekap.getValueAt(row, 2));

            int totalBintangDikurangi = 0;
            for (RekapBelajar r : rekapDAO.ambilRekapBySiswa(guruAktif.getKelompok(), idSiswa)) {
                if (kategori.equalsIgnoreCase(r.getKategori())) {
                    totalBintangDikurangi += r.getSkorDidapat();
                }
            }

            rekapDAO.resetPengerjaanSiswa(idSiswa, guruAktif.getKelompok(), kategori, totalBintangDikurangi);
            muatTabelRekap(txtCariSiswa.getText().trim());
            muatTabelSiswa();
            JOptionPane.showMessageDialog(this, "Riwayat kategori '" + kategori + "' direset. Anak dapat mengerjakan ulang!");
        });

        btnCsvIndividu.addActionListener(e -> eksporCsvKelas(false));
        btnCsvKelas.addActionListener(e -> eksporCsvKelas(true));
        btnZipSemua.addActionListener(e -> eksporZipSemua());

        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelRekap), BorderLayout.CENTER);
        return panel;
    }

    private void muatTabelRekap(String filterNama) {
        modelRekap.setRowCount(0);
        String kataKunci = filterNama == null ? "" : filterNama.toLowerCase();
        List<Siswa> daftarSiswa = siswaDAO.ambilByKelompokDanGuru(guruAktif.getKelompok(), guruAktif.getId());
        for (Siswa s : daftarSiswa) {
            if (!kataKunci.isEmpty() && !s.getNama().toLowerCase().contains(kataKunci)) {
                continue;
            }
            for (RekapBelajar r : rekapDAO.ambilRekapBySiswa(guruAktif.getKelompok(), s.getId())) {
                String status = r.getSkorDidapat() > 0 ? "Benar (+" + r.getSkorDidapat() + " Bintang)" : "Salah (0 Bintang)";
                modelRekap.addRow(new Object[]{
                        r.getIdSiswa(),
                        r.getNamaAnak(),
                        r.getKategori(),
                        r.getJudulMateri(),
                        r.getSkorDidapat(),
                        status
                });
            }
        }
    }

    private void eksporCsvKelas(boolean gabungan) {
        int selectedRow = tabelRekap.getSelectedRow();
        if (!gabungan && selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris siswa di tabel rekap untuk ekspor CSV individu.");
            return;
        }
        int idSiswaTarget = !gabungan ? (int) modelRekap.getValueAt(selectedRow, 0) : -1;

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(gabungan ? "rekap_kelas.csv" : "rapor_individu.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(fc.getSelectedFile(), StandardCharsets.UTF_8)) {
            pw.println("ID Siswa,Nama,Kategori,Materi,Skor,Status");
            for (int i = 0; i < modelRekap.getRowCount(); i++) {
                if (!gabungan && ((int) modelRekap.getValueAt(i, 0)) != idSiswaTarget) {
                    continue;
                }
                pw.println(modelRekap.getValueAt(i, 0) + "," + modelRekap.getValueAt(i, 1) + ","
                        + modelRekap.getValueAt(i, 2) + "," + modelRekap.getValueAt(i, 3) + ","
                        + modelRekap.getValueAt(i, 4) + "," + modelRekap.getValueAt(i, 5));
            }
            JOptionPane.showMessageDialog(this, "Ekspor CSV berhasil!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor CSV: " + ex.getMessage());
        }
    }

    private void eksporZipSemua() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("semua_rapor_siswa.zip"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(fc.getSelectedFile()))) {
            for (Siswa s : siswaDAO.ambilByKelompokDanGuru(guruAktif.getKelompok(), guruAktif.getId())) {
                zos.putNextEntry(new ZipEntry("Rapor_" + s.getNama().replaceAll("\\s+", "_") + ".csv"));
                StringBuilder sb = new StringBuilder();
                sb.append("Nama,Usia,Kelompok,Total Bintang\n");
                sb.append(s.getNama()).append(",").append(s.getUsia()).append(",")
                  .append(s.getKelompok()).append(",").append(s.getTotalBintang()).append("\n\n");
                sb.append("Kategori,Materi,Skor\n");
                for (RekapBelajar r : rekapDAO.ambilRekapBySiswa(guruAktif.getKelompok(), s.getId())) {
                    sb.append(r.getKategori()).append(",").append(r.getJudulMateri())
                      .append(",").append(r.getSkorDidapat()).append("\n");
                }
                zos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
            JOptionPane.showMessageDialog(this, "Ekspor ZIP berhasil!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor ZIP: " + ex.getMessage());
        }
    }

    // ==================== TAB 4: REKAP KUNCI JAWABAN ====================
    private JPanel buatPanelKunciJawaban() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        modelKunci = new DefaultTableModel(new String[]{"Materi", "Pertanyaan", "Kunci Jawaban"}, 0);
        JTable tabel = new JTable(modelKunci);
        muatTabelKunciJawaban();
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return panel;
    }

    private void muatTabelKunciJawaban() {
        if (modelKunci == null) return;
        modelKunci.setRowCount(0);
        for (MateriSoal m : ambilMateriGuru()) {
            for (Soal s : soalDAO.ambilByIdMateri(m.getIdMateri())) {
                modelKunci.addRow(new Object[]{m.getJudulMateri(), s.getPertanyaan(), s.getJawabanBenar()});
            }
        }
    }

    // ==================== TAB 5: PROFIL & AKUN GURU ====================
    private JPanel buatPanelProfilGuru() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Edit Profil Sendiri
        JPanel pEdit = new JPanel(new GridLayout(4, 2, 8, 8));
        pEdit.setBorder(BorderFactory.createTitledBorder("Edit Profil Saya"));
        JTextField txtNama = new JTextField(guruAktif.getNama());
        JTextField txtUser = new JTextField(guruAktif.getUsername());
        JPasswordField txtPass = new JPasswordField(guruAktif.getPassword());
        JButton btnUpdate = new JButton("Simpan Profil");

        pEdit.add(new JLabel("Nama:")); pEdit.add(txtNama);
        pEdit.add(new JLabel("Username:")); pEdit.add(txtUser);
        pEdit.add(new JLabel("Password:")); pEdit.add(txtPass);
        pEdit.add(new JLabel("")); pEdit.add(btnUpdate);

        btnUpdate.addActionListener(e -> {
            try {
                guruAktif.setNama(txtNama.getText().trim());
                guruAktif.setUsername(txtUser.getText().trim());
                guruAktif.setPassword(new String(txtPass.getPassword()).trim());
                guruDAO.ubah(guruAktif);
                setTitle("Panel Wali Kelas — " + guruAktif.getNama());
                lblHeader.setText("  " + guruAktif.getRingkasanProfil());
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui!");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Tambah Akun Guru Baru
        JPanel pBaru = new JPanel(new GridLayout(5, 2, 8, 8));
        pBaru.setBorder(BorderFactory.createTitledBorder("Tambah Wali Kelas Baru"));
        JTextField txtNamaB = new JTextField();
        JTextField txtUserB = new JTextField();
        JPasswordField txtPassB = new JPasswordField();
        JComboBox<String> cbKelompokB = new JComboBox<>(new String[]{"PAUD", "TK A", "TK B"});
        JButton btnTambahB = new JButton("Daftarkan Guru");

        pBaru.add(new JLabel("Nama:")); pBaru.add(txtNamaB);
        pBaru.add(new JLabel("Username:")); pBaru.add(txtUserB);
        pBaru.add(new JLabel("Password:")); pBaru.add(txtPassB);
        pBaru.add(new JLabel("Kelompok:")); pBaru.add(cbKelompokB);
        pBaru.add(new JLabel("")); pBaru.add(btnTambahB);

        btnTambahB.addActionListener(e -> {
            try {
                Guru baru = new Guru();
                baru.setNama(txtNamaB.getText().trim());
                baru.setUsername(txtUserB.getText().trim());
                baru.setPassword(new String(txtPassB.getPassword()).trim());
                baru.setKelompok((String) cbKelompokB.getSelectedItem());
                guruDAO.tambah(baru);
                txtNamaB.setText("");
                txtUserB.setText("");
                txtPassB.setText("");
                JOptionPane.showMessageDialog(this, "Akun wali kelas baru berhasil dibuat!");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.WARNING_MESSAGE);
            }
        });

        panel.add(pEdit);
        panel.add(pBaru);
        return panel;
    }
}