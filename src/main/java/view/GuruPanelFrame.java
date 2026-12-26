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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class GuruPanelFrame extends JFrame {
    private static final Color WARNA_HEADER = new Color(62, 107, 118);
    private static final Color WARNA_BG = new Color(245, 247, 250);

    private final Guru guruAktif;

    private final GuruDAO guruDAO = new GuruDAO();
    private final SiswaDAO siswaDAO = new SiswaDAO();
    private final MateriDAO materiDAO = new MateriDAO();
    private final SoalDAO soalDAO = new SoalDAO();
    private final RekapDAO rekapDAO = new RekapDAO();
    private final SimpleDateFormat fmtWaktu = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.forLanguageTag("id-ID"));

    private JLabel lblHeaderProfil;

    // Tab 1: Kelola Siswa
    private DefaultTableModel modelSiswa;
    private JTable tabelSiswa;
    private JTextField txtNamaSiswa, txtUsiaSiswa;

    // Tab 2: Kelola Materi & Bank Soal
    private JComboBox<String> cbKategoriMateri;
    private JComboBox<MateriItem> cbSesiAktif;
    private JTextField txtJudulSesi;
    private JComboBox<String> cbStatusKunci;
    private JCheckBox chkPakaiBatasWaktu;
    private JSpinner spBatasWaktu;

    private JTextField txtIdSoal;
    private JTextField txtPertanyaan, txtOpsiA, txtOpsiB, txtOpsiC, txtOpsiD;
    private JComboBox<String> cbKunciSoal;
    private JTabbedPane tabsKategoriSoal;
    private final Map<String, DefaultTableModel> mapModelSoal = new LinkedHashMap<>();
    private final Map<String, JTable> mapTabelSoal = new LinkedHashMap<>();
    private final Map<String, List<Soal>> mapDataSoal = new LinkedHashMap<>();
    private boolean sedangSinkronMateri = false;

    // Tab 3: Rekap Hasil Belajar
    private JTextField txtCariSiswa;
    private JPanel panelDaftarKartuSiswa;
    private JLabel lblInfoSiswaRekap;
    private JComboBox<String> cbKategoriReset;
    private DefaultTableModel modelRaporSiswa;
    private int idSiswaTerpilihRekap = -1;

    // Tab 4: Rekap Kunci Jawaban
    private final Map<String, DefaultTableModel> mapModelKunci = new LinkedHashMap<>();

    public GuruPanelFrame(Guru guruAktif) {
        this.guruAktif = guruAktif;

        setTitle("Panel Guru [" + guruAktif.getKelompok() + "] — " + guruAktif.getNama());
        setSize(1140, 720);
        setMinimumSize(new Dimension(1000, 640));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(WARNA_BG);

        add(buatHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Kelola Data Siswa", buatPanelSiswa());
        tabs.addTab("Kelola Materi & Bank Soal", buatPanelMateriDanSoal());
        tabs.addTab("Rekap Hasil Belajar", buatPanelRekap());
        tabs.addTab("Rekap Kunci Jawaban", buatPanelKunciJawaban());
        tabs.addTab("Profil & Akun Guru", buatPanelProfilGuru());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WARNA_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        // Polimorfisme dari abstract class Pengguna
        Pengguna p = guruAktif;
        lblHeaderProfil = new JLabel("Akun Aktif: " + p.getRingkasanProfil() + "  (Username: " + guruAktif.getUsername() + ")");
        lblHeaderProfil.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHeaderProfil.setForeground(Color.WHITE);

        JLabel lblKelompok = new JLabel("Kelompok Ampu: " + guruAktif.getKelompok());
        lblKelompok.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKelompok.setForeground(new Color(255, 224, 130));

        header.add(lblHeaderProfil, BorderLayout.WEST);
        header.add(lblKelompok, BorderLayout.EAST);
        return header;
    }

    private String[] getDaftarKategoriKelompok() {
        if ("TK A".equalsIgnoreCase(guruAktif.getKelompok())) {
            return new String[]{"Berhitung Dasar", "Huruf & Kata", "Bentuk & Pola"};
        }
        if ("TK B".equalsIgnoreCase(guruAktif.getKelompok())) {
            return new String[]{"Numerasi Bertahap", "Literasi & Cerita", "Logika & Sebab-Akibat"};
        }
        return new String[]{"Warna & Bentuk", "Angka Dasar", "Hewan & Suara"};
    }

    private DefaultTableModel buatModelTabel(String[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private List<MateriSoal> ambilMateriGuru() {
        return materiDAO.tampilkanSemua().stream()
                .filter(m -> m.getIdGuru() == guruAktif.getId()
                        && guruAktif.getKelompok().equalsIgnoreCase(m.getKelompok()))
                .toList();
    }

    // ==================== TAB 1: KELOLA DATA SISWA ====================
    private JPanel buatPanelSiswa() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(WARNA_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Data Siswa Kelas " + guruAktif.getKelompok() + " — " + guruAktif.getNama()));

        txtNamaSiswa = new JTextField(20);
        txtUsiaSiswa = new JTextField(4);
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        form.add(new JLabel("Nama Siswa:"));
        form.add(txtNamaSiswa);
        form.add(new JLabel("Usia (2-7 thn):"));
        form.add(txtUsiaSiswa);
        form.add(btnTambah);
        form.add(btnUbah);
        form.add(btnHapus);
        form.add(btnBersihkan);

        modelSiswa = buatModelTabel(new String[]{"ID", "Nama Siswa", "Usia (thn)", "Kelompok", "Total Bintang"});
        tabelSiswa = new JTable(modelSiswa);
        tabelSiswa.setRowHeight(24);
        tabelSiswa.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        muatTabelSiswa();

        tabelSiswa.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tabelSiswa.getSelectedRow();
                if (row >= 0) {
                    txtNamaSiswa.setText(String.valueOf(modelSiswa.getValueAt(row, 1)));
                    txtUsiaSiswa.setText(String.valueOf(modelSiswa.getValueAt(row, 2)));
                }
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
                muatDaftarKartuRekap();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Usia harus berupa angka (2 sampai 7).", "Validasi", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnUbah.addActionListener(e -> {
            int row = tabelSiswa.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih siswa di tabel terlebih dahulu.");
                return;
            }
            try {
                int id = (int) modelSiswa.getValueAt(row, 0);
                int bintang = (int) modelSiswa.getValueAt(row, 4);
                String nama = txtNamaSiswa.getText().trim();
                int usia = Integer.parseInt(txtUsiaSiswa.getText().trim());
                Siswa s = new Siswa(id, guruAktif.getId(), nama, usia, guruAktif.getKelompok(), bintang);
                siswaDAO.ubah(s);
                muatTabelSiswa();
                muatDaftarKartuRekap();
                JOptionPane.showMessageDialog(this, "Data siswa berhasil diperbarui.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Usia harus berupa angka (2 sampai 7).", "Validasi", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHapus.addActionListener(e -> {
            int row = tabelSiswa.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih siswa yang ingin dihapus terlebih dahulu.");
                return;
            }
            int id = (int) modelSiswa.getValueAt(row, 0);
            String nama = String.valueOf(modelSiswa.getValueAt(row, 1));
            int konfirmasi = JOptionPane.showConfirmDialog(this,
                    "Hapus data siswa '" + nama + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (konfirmasi == JOptionPane.YES_OPTION) {
                siswaDAO.hapusByKelompokDanGuru(guruAktif.getKelompok(), id, guruAktif.getId());
                if (idSiswaTerpilihRekap == id) {
                    idSiswaTerpilihRekap = -1;
                }
                txtNamaSiswa.setText("");
                txtUsiaSiswa.setText("");
                muatTabelSiswa();
                muatDaftarKartuRekap();
            }
        });

        btnBersihkan.addActionListener(e -> {
            tabelSiswa.clearSelection();
            txtNamaSiswa.setText("");
            txtUsiaSiswa.setText("");
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelSiswa), BorderLayout.CENTER);
        return panel;
    }

    private void muatTabelSiswa() {
        if (modelSiswa == null) return;
        modelSiswa.setRowCount(0);
        for (Siswa s : siswaDAO.ambilByKelompokDanGuru(guruAktif.getKelompok(), guruAktif.getId())) {
            modelSiswa.addRow(new Object[]{s.getId(), s.getNama(), s.getUsia(), s.getKelompok(), s.getTotalBintang()});
        }
    }

    // ==================== TAB 2: KELOLA MATERI & BANK SOAL ====================
    private JPanel buatPanelMateriDanSoal() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(WARNA_BG);
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // 1. Panel Pengaturan Sesi Materi
        JPanel panelMateri = new JPanel(new GridBagLayout());
        panelMateri.setBackground(Color.WHITE);
        panelMateri.setBorder(BorderFactory.createTitledBorder("Pengaturan Sesi Materi, Kunci Akses & Batas Waktu Pengerjaan"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbKategoriMateri = new JComboBox<>(getDaftarKategoriKelompok());
        cbSesiAktif = new JComboBox<>();
        txtJudulSesi = new JTextField();
        cbStatusKunci = new JComboBox<>(new String[]{"TERBUKA", "TERKUNCI"});
        chkPakaiBatasWaktu = new JCheckBox("Aktifkan Batas Waktu");
        chkPakaiBatasWaktu.setOpaque(false);

        spBatasWaktu = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.MINUTE));
        spBatasWaktu.setEditor(new JSpinner.DateEditor(spBatasWaktu, "yyyy-MM-dd HH:mm"));
        spBatasWaktu.setEnabled(false);

        chkPakaiBatasWaktu.addActionListener(e -> spBatasWaktu.setEnabled(chkPakaiBatasWaktu.isSelected()));

        JButton btnBuatSesi = new JButton("+ Buat Sesi Baru");
        JButton btnSimpanSesi = new JButton("Simpan Kunci & Batas Waktu");
        btnSimpanSesi.setBackground(WARNA_HEADER);
        btnSimpanSesi.setForeground(Color.WHITE);
        btnSimpanSesi.setFocusPainted(false);
        JButton btnHapusSesi = new JButton("Hapus Sesi");

        // Baris 0: Kategori & Sesi Aktif
        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; panelMateri.add(new JLabel("1. Kategori:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.35; panelMateri.add(cbKategoriMateri, gbc);
        gbc.gridx = 2; gbc.weightx = 0; panelMateri.add(new JLabel("2. Pilih Sesi Materi Aktif:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.65; gbc.gridwidth = 2; panelMateri.add(cbSesiAktif, gbc);
        gbc.gridwidth = 1;

        // Baris 1: Judul Sesi, Status Kunci, Batas Waktu
        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; panelMateri.add(new JLabel("3. Judul Sesi / Materi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.35; panelMateri.add(txtJudulSesi, gbc);
        gbc.gridx = 2; gbc.weightx = 0; panelMateri.add(new JLabel("4. Status & Batas Waktu:"), gbc);

        JPanel panelKunciWaktu = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelKunciWaktu.setOpaque(false);
        panelKunciWaktu.add(cbStatusKunci);
        panelKunciWaktu.add(chkPakaiBatasWaktu);
        panelKunciWaktu.add(spBatasWaktu);
        gbc.gridx = 3; gbc.weightx = 0.65; gbc.gridwidth = 2; panelMateri.add(panelKunciWaktu, gbc);
        gbc.gridwidth = 1;

        // Baris 2: Aksi Sesi
        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0; panelMateri.add(new JLabel("Aksi Sesi Materi:"), gbc);
        JPanel panelBtnSesi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelBtnSesi.setOpaque(false);
        panelBtnSesi.add(btnBuatSesi);
        panelBtnSesi.add(btnSimpanSesi);
        panelBtnSesi.add(btnHapusSesi);
        gbc.gridx = 1; gbc.gridwidth = 4; gbc.weightx = 1.0; panelMateri.add(panelBtnSesi, gbc);
        gbc.gridwidth = 1;

        // 2. Panel Input / Edit Butir Soal
        JPanel panelFormSoal = new JPanel(new GridBagLayout());
        panelFormSoal.setBackground(Color.WHITE);
        panelFormSoal.setBorder(BorderFactory.createTitledBorder("Input / Edit Butir Soal pada Sesi Materi Terpilih"));
        GridBagConstraints gs = new GridBagConstraints();
        gs.insets = new Insets(4, 6, 4, 6);
        gs.fill = GridBagConstraints.HORIZONTAL;

        txtIdSoal = new JTextField();
        txtIdSoal.setEditable(false);
        txtIdSoal.setBackground(new Color(238, 241, 244));
        txtPertanyaan = new JTextField();
        txtOpsiA = new JTextField();
        txtOpsiB = new JTextField();
        txtOpsiC = new JTextField();
        txtOpsiD = new JTextField();
        cbKunciSoal = new JComboBox<>(new String[]{"A", "B", "C", "D"});

        JButton btnTambahSoal = new JButton("Tambah Soal");
        JButton btnUbahSoal = new JButton("Simpan Edit Soal");
        JButton btnHapusSoal = new JButton("Hapus Soal");
        JButton btnResetSoal = new JButton("Reset Form");

        // Baris 0: ID Soal & Kunci Jawaban
        gs.gridy = 0;
        gs.gridx = 0; gs.weightx = 0; panelFormSoal.add(new JLabel("ID Soal:"), gs);
        gs.gridx = 1; gs.weightx = 0.45; panelFormSoal.add(txtIdSoal, gs);
        gs.gridx = 2; gs.weightx = 0; panelFormSoal.add(new JLabel("Kunci Jawaban:"), gs);
        gs.gridx = 3; gs.weightx = 0.45; panelFormSoal.add(cbKunciSoal, gs);

        // Baris 1: Pertanyaan & Pilihan A
        gs.gridy = 1;
        gs.gridx = 0; gs.weightx = 0; panelFormSoal.add(new JLabel("Pertanyaan:"), gs);
        gs.gridx = 1; gs.weightx = 0.45; panelFormSoal.add(txtPertanyaan, gs);
        gs.gridx = 2; gs.weightx = 0; panelFormSoal.add(new JLabel("Pilihan A:"), gs);
        gs.gridx = 3; gs.weightx = 0.45; panelFormSoal.add(txtOpsiA, gs);

        // Baris 2: Pilihan B & Pilihan C
        gs.gridy = 2;
        gs.gridx = 0; gs.weightx = 0; panelFormSoal.add(new JLabel("Pilihan B:"), gs);
        gs.gridx = 1; gs.weightx = 0.45; panelFormSoal.add(txtOpsiB, gs);
        gs.gridx = 2; gs.weightx = 0; panelFormSoal.add(new JLabel("Pilihan C:"), gs);
        gs.gridx = 3; gs.weightx = 0.45; panelFormSoal.add(txtOpsiC, gs);

        // Baris 3: Pilihan D & Aksi Soal
        gs.gridy = 3;
        gs.gridx = 0; gs.weightx = 0; panelFormSoal.add(new JLabel("Pilihan D:"), gs);
        gs.gridx = 1; gs.weightx = 0.45; panelFormSoal.add(txtOpsiD, gs);
        gs.gridx = 2; gs.weightx = 0; panelFormSoal.add(new JLabel("Aksi Soal:"), gs);

        JPanel panelBtnSoal = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelBtnSoal.setOpaque(false);
        panelBtnSoal.add(btnTambahSoal);
        panelBtnSoal.add(btnUbahSoal);
        panelBtnSoal.add(btnHapusSoal);
        panelBtnSoal.add(btnResetSoal);
        gs.gridx = 3; gs.weightx = 0.45; panelFormSoal.add(panelBtnSoal, gs);

        JPanel atasGabungan = new JPanel();
        atasGabungan.setLayout(new BoxLayout(atasGabungan, BoxLayout.Y_AXIS));
        atasGabungan.setOpaque(false);
        atasGabungan.add(panelMateri);
        atasGabungan.add(Box.createVerticalStrut(8));
        atasGabungan.add(panelFormSoal);

        // 3. Panel Bawah: Sub-tab Bank Soal per Kategori
        tabsKategoriSoal = new JTabbedPane();
        tabsKategoriSoal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        for (String kategori : getDaftarKategoriKelompok()) {
            DefaultTableModel model = buatModelTabel(new String[]{"ID", "Sesi / Materi", "Pertanyaan", "A", "B", "C", "D", "Kunci"});
            JTable tabel = new JTable(model);
            tabel.setRowHeight(23);
            tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            tabel.getColumnModel().getColumn(0).setPreferredWidth(40);
            tabel.getColumnModel().getColumn(1).setPreferredWidth(180);
            tabel.getColumnModel().getColumn(2).setPreferredWidth(240);

            mapModelSoal.put(kategori, model);
            mapTabelSoal.put(kategori, tabel);
            mapDataSoal.put(kategori, new ArrayList<>());

            tabel.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    int row = tabel.getSelectedRow();
                    List<Soal> daftar = mapDataSoal.get(kategori);
                    if (row >= 0 && daftar != null && row < daftar.size()) {
                        isiFormDariSoalTerpilih(kategori, daftar.get(row));
                    }
                }
            });

            tabsKategoriSoal.addTab(kategori, new JScrollPane(tabel));
        }

        // Listener sinkronisasi kategori antara dropdown atas & sub-tab bawah
        cbKategoriMateri.addActionListener(e -> {
            if (sedangSinkronMateri) return;
            sedangSinkronMateri = true;
            String kat = (String) cbKategoriMateri.getSelectedItem();
            if (kat != null) {
                int idx = tabsKategoriSoal.indexOfTab(kat);
                if (idx >= 0) tabsKategoriSoal.setSelectedIndex(idx);
            }
            muatSesiByKategori(-1);
            sedangSinkronMateri = false;
        });

        tabsKategoriSoal.addChangeListener(e -> {
            if (sedangSinkronMateri) return;
            int idx = tabsKategoriSoal.getSelectedIndex();
            if (idx >= 0) {
                sedangSinkronMateri = true;
                String kat = tabsKategoriSoal.getTitleAt(idx);
                cbKategoriMateri.setSelectedItem(kat);
                muatSesiByKategori(-1);
                sedangSinkronMateri = false;
            }
        });

        cbSesiAktif.addActionListener(e -> {
            if (!sedangSinkronMateri) {
                isiFormPengaturanMateri();
            }
        });

        // Aksi tombol Sesi Materi
        btnBuatSesi.addActionListener(e -> buatSesiMateriBaru());
        btnSimpanSesi.addActionListener(e -> simpanPengaturanSesiAktif());
        btnHapusSesi.addActionListener(e -> hapusSesiAktif());

        // Aksi tombol Butir Soal
        btnTambahSoal.addActionListener(e -> simpanButirSoal(false));
        btnUbahSoal.addActionListener(e -> simpanButirSoal(true));
        btnHapusSoal.addActionListener(e -> hapusButirSoalTerpilih());
        btnResetSoal.addActionListener(e -> resetFormSoal());

        root.add(atasGabungan, BorderLayout.NORTH);
        root.add(tabsKategoriSoal, BorderLayout.CENTER);

        muatSesiByKategori(-1);
        muatSemuaTabelSoal();
        return root;
    }

    private void muatSesiByKategori(int idMateriTarget) {
        String kategori = (String) cbKategoriMateri.getSelectedItem();
        cbSesiAktif.removeAllItems();
        if (kategori == null) {
            isiFormPengaturanMateri();
            return;
        }
        MateriItem terpilih = null;
        for (MateriSoal m : ambilMateriGuru()) {
            if (kategori.equalsIgnoreCase(m.getKategori())) {
                MateriItem item = new MateriItem(m);
                cbSesiAktif.addItem(item);
                if (m.getIdMateri() == idMateriTarget) {
                    terpilih = item;
                }
            }
        }
        if (terpilih != null) {
            cbSesiAktif.setSelectedItem(terpilih);
        }
        isiFormPengaturanMateri();
    }

    private void isiFormPengaturanMateri() {
        MateriItem item = (MateriItem) cbSesiAktif.getSelectedItem();
        if (item == null) {
            txtJudulSesi.setText("");
            cbStatusKunci.setSelectedItem("TERBUKA");
            chkPakaiBatasWaktu.setSelected(false);
            spBatasWaktu.setEnabled(false);
            return;
        }
        MateriSoal m = item.materi;
        txtJudulSesi.setText(m.getJudulMateri());
        cbStatusKunci.setSelectedItem(m.isTerkunci() ? "TERKUNCI" : "TERBUKA");
        if (m.getBatasWaktu() != null) {
            chkPakaiBatasWaktu.setSelected(true);
            spBatasWaktu.setEnabled(true);
            spBatasWaktu.setValue(new Date(m.getBatasWaktu().getTime()));
        } else {
            chkPakaiBatasWaktu.setSelected(false);
            spBatasWaktu.setEnabled(false);
        }
    }

    private void buatSesiMateriBaru() {
        String kategori = (String) cbKategoriMateri.getSelectedItem();
        String judul = txtJudulSesi.getText().trim();
        if (kategori == null || judul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi Judul Sesi / Materi terlebih dahulu!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            MateriSoal m = new MateriSoal();
            m.setIdGuru(guruAktif.getId());
            m.setKelompok(guruAktif.getKelompok());
            m.setKategori(kategori);
            m.setJudulMateri(judul);
            m.setStatusKunci((String) cbStatusKunci.getSelectedItem());
            m.setBatasWaktu(ambilTimestampSpinner());
            materiDAO.tambah(m);

            sedangSinkronMateri = true;
            muatSesiByKategori(-1);
            if (cbSesiAktif.getItemCount() > 0) {
                cbSesiAktif.setSelectedIndex(cbSesiAktif.getItemCount() - 1);
                isiFormPengaturanMateri();
            }
            sedangSinkronMateri = false;

            muatSemuaTabelSoal();
            muatSemuaTabelKunciJawaban();
            muatDaftarKartuRekap();
            JOptionPane.showMessageDialog(this, "Sesi materi baru berhasil ditambahkan.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpanPengaturanSesiAktif() {
        MateriItem item = (MateriItem) cbSesiAktif.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Pilih sesi materi terlebih dahulu (atau klik '+ Buat Sesi Baru').");
            return;
        }
        String judul = txtJudulSesi.getText().trim();
        if (judul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul sesi tidak boleh kosong!");
            return;
        }
        int idMateri = item.materi.getIdMateri();
        String status = (String) cbStatusKunci.getSelectedItem();
        Timestamp batas = ambilTimestampSpinner();

        materiDAO.ubahPengaturanMateri(idMateri, guruAktif.getId(), judul, status, batas);

        sedangSinkronMateri = true;
        muatSesiByKategori(idMateri);
        sedangSinkronMateri = false;

        muatSemuaTabelSoal();
        muatSemuaTabelKunciJawaban();
        muatDaftarKartuRekap();
        JOptionPane.showMessageDialog(this, "Pengaturan sesi materi berhasil disimpan.");
    }

    private void hapusSesiAktif() {
        MateriItem item = (MateriItem) cbSesiAktif.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Pilih sesi materi yang ingin dihapus.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus sesi materi '" + item.materi.getJudulMateri() + "' beserta seluruh soalnya?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            materiDAO.hapusMateri(item.materi.getIdMateri(), guruAktif.getId());
            sedangSinkronMateri = true;
            muatSesiByKategori(-1);
            sedangSinkronMateri = false;
            resetFormSoal();
            muatSemuaTabelSoal();
            muatSemuaTabelKunciJawaban();
            muatDaftarKartuRekap();
        }
    }

    private Timestamp ambilTimestampSpinner() {
        if (!chkPakaiBatasWaktu.isSelected()) {
            return null;
        }
        Date nilai = (Date) spBatasWaktu.getValue();
        return new Timestamp(nilai.getTime());
    }

    private void muatSemuaTabelSoal() {
        List<MateriSoal> semuaMateri = ambilMateriGuru();
        for (String kategori : getDaftarKategoriKelompok()) {
            DefaultTableModel model = mapModelSoal.get(kategori);
            List<Soal> daftarSimpan = mapDataSoal.get(kategori);
            if (model == null || daftarSimpan == null) continue;

            model.setRowCount(0);
            daftarSimpan.clear();

            for (MateriSoal m : semuaMateri) {
                if (!kategori.equalsIgnoreCase(m.getKategori())) continue;
                for (Soal s : soalDAO.ambilByIdMateri(m.getIdMateri())) {
                    daftarSimpan.add(s);
                    model.addRow(new Object[]{
                            s.getIdSoal(),
                            m.getJudulMateri(),
                            s.getPertanyaan(),
                            s.getPilihanA(),
                            s.getPilihanB(),
                            s.getPilihanC(),
                            s.getPilihanD(),
                            s.getJawabanBenar()
                    });
                }
            }
        }
    }

    private void isiFormDariSoalTerpilih(String kategori, Soal s) {
        sedangSinkronMateri = true;
        cbKategoriMateri.setSelectedItem(kategori);
        muatSesiByKategori(s.getIdMateri());
        sedangSinkronMateri = false;

        txtIdSoal.setText(String.valueOf(s.getIdSoal()));
        txtPertanyaan.setText(s.getPertanyaan());
        txtOpsiA.setText(s.getPilihanA());
        txtOpsiB.setText(s.getPilihanB());
        txtOpsiC.setText(s.getPilihanC());
        txtOpsiD.setText(s.getPilihanD());

        String jawaban = s.getJawabanBenar();
        if (jawaban != null && jawaban.equals(s.getPilihanA())) {
            cbKunciSoal.setSelectedItem("A");
        } else if (jawaban != null && jawaban.equals(s.getPilihanB())) {
            cbKunciSoal.setSelectedItem("B");
        } else if (jawaban != null && jawaban.equals(s.getPilihanC())) {
            cbKunciSoal.setSelectedItem("C");
        } else {
            cbKunciSoal.setSelectedItem("D");
        }
    }

    private void simpanButirSoal(boolean modeEdit) {
        MateriItem item = (MateriItem) cbSesiAktif.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Buat atau pilih Sesi Materi Aktif terlebih dahulu!");
            return;
        }
        if (modeEdit && txtIdSoal.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih baris soal di tabel bawah terlebih dahulu untuk diedit.");
            return;
        }

        String tanya = txtPertanyaan.getText().trim();
        String a = txtOpsiA.getText().trim();
        String b = txtOpsiB.getText().trim();
        String c = txtOpsiC.getText().trim();
        String d = txtOpsiD.getText().trim();

        if (tanya.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pertanyaan dan pilihan A sampai D wajib diisi semua!");
            return;
        }

        String pilihKunci = (String) cbKunciSoal.getSelectedItem();
        String teksKunci = switch (pilihKunci) {
            case "A" -> a;
            case "B" -> b;
            case "C" -> c;
            default -> d;
        };

        try {
            Soal s = new Soal();
            if (modeEdit) {
                s.setIdSoal(Integer.parseInt(txtIdSoal.getText().trim()));
            }
            s.setIdGuru(guruAktif.getId());
            s.setIdMateri(item.materi.getIdMateri());
            s.setKelompok(guruAktif.getKelompok());
            s.setKategori(item.materi.getKategori());
            s.setPertanyaan(tanya);
            s.setPilihanA(a);
            s.setPilihanB(b);
            s.setPilihanC(c);
            s.setPilihanD(d);
            s.setJawabanBenar(teksKunci);
            s.setBobotBintang(1);

            if (modeEdit) {
                soalDAO.ubah(s);
                JOptionPane.showMessageDialog(this, "Butir soal berhasil diperbarui.");
            } else {
                soalDAO.tambah(s);
                JOptionPane.showMessageDialog(this, "Butir soal baru berhasil ditambahkan.");
            }

            resetFormSoal();
            muatSemuaTabelSoal();
            muatSemuaTabelKunciJawaban();
            muatDaftarKartuRekap();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusButirSoalTerpilih() {
        String idTeks = txtIdSoal.getText().trim();
        if (idTeks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih baris soal di tabel terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus soal ID #" + idTeks + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            soalDAO.hapus(Integer.parseInt(idTeks), guruAktif.getId());
            resetFormSoal();
            muatSemuaTabelSoal();
            muatSemuaTabelKunciJawaban();
            muatDaftarKartuRekap();
        }
    }

    private void resetFormSoal() {
        txtIdSoal.setText("");
        txtPertanyaan.setText("");
        txtOpsiA.setText("");
        txtOpsiB.setText("");
        txtOpsiC.setText("");
        txtOpsiD.setText("");
        cbKunciSoal.setSelectedItem("A");
        for (JTable t : mapTabelSoal.values()) {
            t.clearSelection();
        }
    }

    // ==================== TAB 3: REKAP HASIL BELAJAR (PER ANAK) ====================
    private JPanel buatPanelRekap() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(WARNA_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Toolbar atas
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 224)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JPanel kiriCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiriCari.setOpaque(false);
        txtCariSiswa = new JTextField(16);
        JButton btnCari = new JButton("Cari");
        JButton btnTampilSemua = new JButton("Semua");
        kiriCari.add(new JLabel("Cari Nama Siswa:"));
        kiriCari.add(txtCariSiswa);
        kiriCari.add(btnCari);
        kiriCari.add(btnTampilSemua);

        JPanel kananEkspor = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kananEkspor.setOpaque(false);
        JButton btnCsvIndividu = new JButton("Ekspor CSV Individu");
        JButton btnZipSemua = new JButton("Ekspor ZIP Semua Rapor");
        JButton btnCsvKelas = new JButton("Ekspor CSV Kelas");
        kananEkspor.add(btnCsvIndividu);
        kananEkspor.add(btnZipSemua);
        kananEkspor.add(btnCsvKelas);

        toolbar.add(kiriCari, BorderLayout.WEST);
        toolbar.add(kananEkspor, BorderLayout.EAST);

        // Kiri: Daftar Kartu Siswa
        panelDaftarKartuSiswa = new JPanel();
        panelDaftarKartuSiswa.setLayout(new BoxLayout(panelDaftarKartuSiswa, BoxLayout.Y_AXIS));
        panelDaftarKartuSiswa.setBackground(WARNA_BG);
        panelDaftarKartuSiswa.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel penahanKartu = new JPanel(new BorderLayout());
        penahanKartu.setBackground(WARNA_BG);
        penahanKartu.add(panelDaftarKartuSiswa, BorderLayout.NORTH);

        JScrollPane scrollKartu = new JScrollPane(penahanKartu,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollKartu.setBorder(BorderFactory.createTitledBorder("Daftar Siswa (Klik Kartu untuk Lihat Rapor)"));
        scrollKartu.getVerticalScrollBar().setUnitIncrement(14);

        // Kanan: Detail Rapor per Kategori & Materi
        JPanel panelKanan = new JPanel(new BorderLayout(8, 8));
        panelKanan.setBackground(Color.WHITE);
        panelKanan.setBorder(BorderFactory.createTitledBorder("Rapor Perkembangan Belajar Siswa"));

        JPanel headerRapor = new JPanel(new BorderLayout(8, 8));
        headerRapor.setBackground(new Color(238, 245, 247));
        headerRapor.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        lblInfoSiswaRekap = new JLabel("Pilih salah satu kartu siswa di sebelah kiri.");
        lblInfoSiswaRekap.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblInfoSiswaRekap.setForeground(new Color(40, 68, 78));

        JPanel panelReset = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        panelReset.setOpaque(false);
        cbKategoriReset = new JComboBox<>(getDaftarKategoriKelompok());
        JButton btnUlang = new JButton("Izinkan Mengerjakan Ulang");
        panelReset.add(new JLabel("Reset Kategori:"));
        panelReset.add(cbKategoriReset);
        panelReset.add(btnUlang);

        headerRapor.add(lblInfoSiswaRekap, BorderLayout.WEST);
        headerRapor.add(panelReset, BorderLayout.EAST);

        modelRaporSiswa = buatModelTabel(new String[]{"Kategori", "Kotak Materi", "Dikerjakan", "Benar", "Bintang", "Status"});
        JTable tabelRapor = new JTable(modelRaporSiswa);
        tabelRapor.setRowHeight(25);
        tabelRapor.getColumnModel().getColumn(0).setPreferredWidth(140);
        tabelRapor.getColumnModel().getColumn(1).setPreferredWidth(230);

        panelKanan.add(headerRapor, BorderLayout.NORTH);
        panelKanan.add(new JScrollPane(tabelRapor), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollKartu, panelKanan);
        split.setDividerLocation(310);
        split.setResizeWeight(0.28);

        // Listeners
        btnCari.addActionListener(e -> muatDaftarKartuRekap());
        btnTampilSemua.addActionListener(e -> {
            txtCariSiswa.setText("");
            muatDaftarKartuRekap();
        });
        btnUlang.addActionListener(e -> resetKategoriSiswaTerpilih());
        btnCsvIndividu.addActionListener(e -> eksporCsvIndividu());
        btnCsvKelas.addActionListener(e -> eksporCsvKelas());
        btnZipSemua.addActionListener(e -> eksporZipSemua());

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);

        muatDaftarKartuRekap();
        return panel;
    }

    private void muatDaftarKartuRekap() {
        if (panelDaftarKartuSiswa == null) return;
        panelDaftarKartuSiswa.removeAll();

        String filter = (txtCariSiswa == null) ? "" : txtCariSiswa.getText().trim().toLowerCase();
        List<Siswa> daftarSiswa = siswaDAO.ambilByKelompokDanGuru(guruAktif.getKelompok(), guruAktif.getId());
        List<Siswa> tersaring = new ArrayList<>();
        for (Siswa s : daftarSiswa) {
            if (filter.isEmpty() || s.getNama().toLowerCase().contains(filter)) {
                tersaring.add(s);
            }
        }

        Siswa siswaAktifRekap = null;
        for (Siswa s : tersaring) {
            if (s.getId() == idSiswaTerpilihRekap) {
                siswaAktifRekap = s;
                break;
            }
        }
        if (siswaAktifRekap == null && !tersaring.isEmpty()) {
            siswaAktifRekap = tersaring.get(0);
            idSiswaTerpilihRekap = siswaAktifRekap.getId();
        }

        if (tersaring.isEmpty()) {
            JLabel lblKosong = new JLabel("Tidak ada siswa yang cocok.");
            lblKosong.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            lblKosong.setForeground(Color.GRAY);
            panelDaftarKartuSiswa.add(lblKosong);
            idSiswaTerpilihRekap = -1;
        } else {
            for (Siswa s : tersaring) {
                boolean terpilih = (s.getId() == idSiswaTerpilihRekap);
                panelDaftarKartuSiswa.add(buatKartuSiswaRekap(s, terpilih));
                panelDaftarKartuSiswa.add(Box.createVerticalStrut(8));
            }
        }

        panelDaftarKartuSiswa.revalidate();
        panelDaftarKartuSiswa.repaint();
        tampilkanDetailRaporSiswa(siswaAktifRekap);
    }

    private JPanel buatKartuSiswaRekap(Siswa s, boolean terpilih) {
        List<RekapBelajar> riwayat = rekapDAO.ambilRekapBySiswa(guruAktif.getKelompok(), s.getId());
        int totalDikerjakan = riwayat.size();

        JPanel kartu = new JPanel(new BorderLayout(4, 4));
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        kartu.setBackground(terpilih ? new Color(224, 240, 245) : Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(terpilih ? WARNA_HEADER : new Color(205, 212, 218), terpilih ? 2 : 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel lblNama = new JLabel(s.getNama() + " (" + s.getUsia() + " thn)");
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNama.setForeground(new Color(35, 50, 60));

        JLabel lblMeta = new JLabel("Total Bintang: " + s.getTotalBintang() + "  |  Soal Dikerjakan: " + totalDikerjakan);
        lblMeta.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMeta.setForeground(new Color(85, 100, 110));

        kartu.add(lblNama, BorderLayout.NORTH);
        kartu.add(lblMeta, BorderLayout.SOUTH);

        kartu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                idSiswaTerpilihRekap = s.getId();
                muatDaftarKartuRekap();
            }
        });
        return kartu;
    }

    private void tampilkanDetailRaporSiswa(Siswa siswa) {
        if (modelRaporSiswa == null) return;
        modelRaporSiswa.setRowCount(0);

        if (siswa == null) {
            lblInfoSiswaRekap.setText("Pilih salah satu kartu siswa di sebelah kiri.");
            return;
        }

        lblInfoSiswaRekap.setText(siswa.getNama() + " (" + siswa.getKelompok() + ", "
                + siswa.getUsia() + " thn) — Total Bintang: " + siswa.getTotalBintang());

        for (RingkasanMateriBaris baris : hitungRingkasanRaporSiswa(siswa)) {
            modelRaporSiswa.addRow(new Object[]{
                    baris.kategori,
                    baris.judulMateri,
                    baris.dikerjakan + " / " + baris.totalSoal,
                    baris.benar,
                    baris.bintang,
                    baris.status
            });
        }
    }

    private List<RingkasanMateriBaris> hitungRingkasanRaporSiswa(Siswa siswa) {
        List<RingkasanMateriBaris> hasil = new ArrayList<>();
        List<MateriSoal> semuaMateri = ambilMateriGuru();
        List<RekapBelajar> riwayatSiswa = rekapDAO.ambilRekapBySiswa(guruAktif.getKelompok(), siswa.getId());

        for (String kategori : getDaftarKategoriKelompok()) {
            for (MateriSoal m : semuaMateri) {
                if (!kategori.equalsIgnoreCase(m.getKategori())) continue;
                int totalSoal = soalDAO.ambilByIdMateri(m.getIdMateri()).size();
                int dikerjakan = 0;
                int benar = 0;
                int bintang = 0;

                for (RekapBelajar r : riwayatSiswa) {
                    boolean cocokMateri = (r.getIdMateri() == m.getIdMateri())
                            || (r.getIdMateri() == 0 && m.getJudulMateri().equalsIgnoreCase(r.getJudulMateri()));
                    if (cocokMateri) {
                        dikerjakan++;
                        if (r.getSkorDidapat() > 0) {
                            benar++;
                            bintang += r.getSkorDidapat();
                        }
                    }
                }

                String status;
                if (totalSoal == 0) {
                    status = "Belum Ada Soal";
                } else if (dikerjakan == 0) {
                    status = "Belum Dikerjakan";
                } else if (dikerjakan >= totalSoal) {
                    status = "Selesai";
                } else {
                    status = "Sebagian";
                }

                hasil.add(new RingkasanMateriBaris(kategori, m.getJudulMateri(), totalSoal, dikerjakan, benar, bintang, status));
            }
        }
        return hasil;
    }

    private Siswa cariSiswaRekapAktif() {
        if (idSiswaTerpilihRekap < 0) return null;
        for (Siswa s : siswaDAO.ambilByKelompokDanGuru(guruAktif.getKelompok(), guruAktif.getId())) {
            if (s.getId() == idSiswaTerpilihRekap) return s;
        }
        return null;
    }

    private void resetKategoriSiswaTerpilih() {
        Siswa siswa = cariSiswaRekapAktif();
        if (siswa == null) {
            JOptionPane.showMessageDialog(this, "Pilih kartu siswa terlebih dahulu.");
            return;
        }
        String kategori = (String) cbKategoriReset.getSelectedItem();
        if (kategori == null) return;

        int totalBintangDikurangi = 0;
        int jumlahRiwayat = 0;
        for (RekapBelajar r : rekapDAO.ambilRekapBySiswa(guruAktif.getKelompok(), siswa.getId())) {
            if (kategori.equalsIgnoreCase(r.getKategori())) {
                totalBintangDikurangi += r.getSkorDidapat();
                jumlahRiwayat++;
            }
        }
        if (jumlahRiwayat == 0) {
            JOptionPane.showMessageDialog(this, siswa.getNama() + " belum memiliki riwayat pada kategori '" + kategori + "'.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Reset riwayat kategori '" + kategori + "' untuk " + siswa.getNama()
                        + "?\nBintang akan dikurangi sebanyak " + totalBintangDikurangi + " agar anak dapat mengerjakan ulang.",
                "Konfirmasi Reset Pengerjaan", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            rekapDAO.resetPengerjaanSiswa(siswa.getId(), guruAktif.getKelompok(), kategori, totalBintangDikurangi);
            muatTabelSiswa();
            muatDaftarKartuRekap();
            JOptionPane.showMessageDialog(this, "Riwayat kategori '" + kategori + "' berhasil direset.");
        }
    }

    private String escapeCsv(String teks) {
        if (teks == null) return "";
        if (teks.contains(",") || teks.contains("\"") || teks.contains("\n")) {
            return "\"" + teks.replace("\"", "\"\"") + "\"";
        }
        return teks;
    }

    private String bangunIsiCsvSiswa(Siswa s) {
        StringBuilder sb = new StringBuilder();
        sb.append("Nama Siswa,Usia,Kelompok,Wali Kelas,Total Bintang\n");
        sb.append(escapeCsv(s.getNama())).append(",")
                .append(s.getUsia()).append(",")
                .append(escapeCsv(s.getKelompok())).append(",")
                .append(escapeCsv(guruAktif.getNama())).append(",")
                .append(s.getTotalBintang()).append("\n\n");
        sb.append("Kategori,Kotak Materi,Dikerjakan,Benar,Bintang,Status\n");
        for (RingkasanMateriBaris b : hitungRingkasanRaporSiswa(s)) {
            sb.append(escapeCsv(b.kategori)).append(",")
                    .append(escapeCsv(b.judulMateri)).append(",")
                    .append(b.dikerjakan).append("/").append(b.totalSoal).append(",")
                    .append(b.benar).append(",")
                    .append(b.bintang).append(",")
                    .append(escapeCsv(b.status)).append("\n");
        }
        return sb.toString();
    }

    private void eksporCsvIndividu() {
        Siswa s = cariSiswaRekapAktif();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Pilih kartu siswa terlebih dahulu untuk ekspor CSV individu.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Rapor_" + s.getNama().replaceAll("\\s+", "_") + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(fc.getSelectedFile(), StandardCharsets.UTF_8)) {
            pw.print(bangunIsiCsvSiswa(s));
            JOptionPane.showMessageDialog(this, "Ekspor rapor individu berhasil!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor CSV: " + ex.getMessage());
        }
    }

    private void eksporCsvKelas() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Rekap_Kelas_" + guruAktif.getKelompok().replaceAll("\\s+", "_") + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(fc.getSelectedFile(), StandardCharsets.UTF_8)) {
            pw.println("ID Siswa,Nama Siswa,Usia,Total Bintang,Kategori,Kotak Materi,Dikerjakan,Benar,Bintang Materi,Status");
            for (Siswa s : siswaDAO.ambilByKelompokDanGuru(guruAktif.getKelompok(), guruAktif.getId())) {
                for (RingkasanMateriBaris b : hitungRingkasanRaporSiswa(s)) {
                    pw.println(s.getId() + "," + escapeCsv(s.getNama()) + "," + s.getUsia() + "," + s.getTotalBintang()
                            + "," + escapeCsv(b.kategori) + "," + escapeCsv(b.judulMateri)
                            + "," + b.dikerjakan + "/" + b.totalSoal + "," + b.benar + "," + b.bintang
                            + "," + escapeCsv(b.status));
                }
            }
            JOptionPane.showMessageDialog(this, "Ekspor CSV gabungan kelas berhasil!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor CSV kelas: " + ex.getMessage());
        }
    }

    private void eksporZipSemua() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Semua_Rapor_" + guruAktif.getKelompok().replaceAll("\\s+", "_") + ".zip"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(fc.getSelectedFile()))) {
            for (Siswa s : siswaDAO.ambilByKelompokDanGuru(guruAktif.getKelompok(), guruAktif.getId())) {
                zos.putNextEntry(new ZipEntry("Rapor_" + s.getNama().replaceAll("\\s+", "_") + ".csv"));
                zos.write(bangunIsiCsvSiswa(s).getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
            JOptionPane.showMessageDialog(this, "Ekspor ZIP seluruh rapor siswa berhasil!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor ZIP: " + ex.getMessage());
        }
    }

    // ==================== TAB 4: REKAP KUNCI JAWABAN (TERKELOMPOK) ====================
    private JPanel buatPanelKunciJawaban() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(WARNA_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTabbedPane tabsKunci = new JTabbedPane();
        tabsKunci.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        for (String kategori : getDaftarKategoriKelompok()) {
            DefaultTableModel model = buatModelTabel(new String[]{"Sesi / Kotak Materi", "No", "Pertanyaan", "Kunci Jawaban Resmi"});
            JTable tabel = new JTable(model);
            tabel.setRowHeight(24);
            tabel.getColumnModel().getColumn(0).setPreferredWidth(220);
            tabel.getColumnModel().getColumn(1).setPreferredWidth(45);
            tabel.getColumnModel().getColumn(2).setPreferredWidth(360);
            tabel.getColumnModel().getColumn(3).setPreferredWidth(180);

            mapModelKunci.put(kategori, model);
            tabsKunci.addTab(kategori, new JScrollPane(tabel));
        }

        muatSemuaTabelKunciJawaban();
        panel.add(tabsKunci, BorderLayout.CENTER);
        return panel;
    }

    private void muatSemuaTabelKunciJawaban() {
        List<MateriSoal> semuaMateri = ambilMateriGuru();
        for (String kategori : getDaftarKategoriKelompok()) {
            DefaultTableModel model = mapModelKunci.get(kategori);
            if (model == null) continue;
            model.setRowCount(0);

            for (MateriSoal m : semuaMateri) {
                if (!kategori.equalsIgnoreCase(m.getKategori())) continue;
                int nomor = 1;
                for (Soal s : soalDAO.ambilByIdMateri(m.getIdMateri())) {
                    model.addRow(new Object[]{m.getJudulMateri(), nomor++, s.getPertanyaan(), s.getJawabanBenar()});
                }
            }
        }
    }

    // ==================== TAB 5: PROFIL & AKUN GURU ====================
    private JPanel buatPanelProfilGuru() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 20));
        panel.setBackground(WARNA_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Edit Profil Sendiri
        JPanel pEdit = new JPanel(new GridBagLayout());
        pEdit.setBackground(Color.WHITE);
        pEdit.setBorder(BorderFactory.createTitledBorder("Edit Profil Saya"));
        GridBagConstraints g1 = new GridBagConstraints();
        g1.insets = new Insets(8, 10, 8, 10);
        g1.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNama = new JTextField(guruAktif.getNama(), 18);
        JTextField txtUser = new JTextField(guruAktif.getUsername(), 18);
        JPasswordField txtPass = new JPasswordField(guruAktif.getPassword(), 18);
        JButton btnUpdate = new JButton("Simpan Perubahan Profil");
        btnUpdate.setBackground(WARNA_HEADER);
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setFocusPainted(false);

        g1.gridy = 0; g1.gridx = 0; g1.weightx = 0; pEdit.add(new JLabel("Nama Wali Kelas:"), g1);
        g1.gridx = 1; g1.weightx = 1; pEdit.add(txtNama, g1);
        g1.gridy = 1; g1.gridx = 0; g1.weightx = 0; pEdit.add(new JLabel("Username:"), g1);
        g1.gridx = 1; g1.weightx = 1; pEdit.add(txtUser, g1);
        g1.gridy = 2; g1.gridx = 0; g1.weightx = 0; pEdit.add(new JLabel("Password:"), g1);
        g1.gridx = 1; g1.weightx = 1; pEdit.add(txtPass, g1);
        g1.gridy = 3; g1.gridx = 1; pEdit.add(btnUpdate, g1);

        btnUpdate.addActionListener(e -> {
            try {
                guruAktif.setNama(txtNama.getText().trim());
                guruAktif.setUsername(txtUser.getText().trim());
                guruAktif.setPassword(new String(txtPass.getPassword()).trim());
                guruDAO.ubah(guruAktif);
                setTitle("Panel Guru [" + guruAktif.getKelompok() + "] — " + guruAktif.getNama());
                lblHeaderProfil.setText("Akun Aktif: " + guruAktif.getRingkasanProfil()
                        + "  (Username: " + guruAktif.getUsername() + ")");
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui!");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Model", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Tambah Akun Guru / Kelas Paralel Baru
        JPanel pBaru = new JPanel(new GridBagLayout());
        pBaru.setBackground(Color.WHITE);
        pBaru.setBorder(BorderFactory.createTitledBorder("Tambah Wali Kelas / Rombel Baru"));
        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(8, 10, 8, 10);
        g2.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNamaB = new JTextField(18);
        JTextField txtUserB = new JTextField(18);
        JPasswordField txtPassB = new JPasswordField(18);
        JComboBox<String> cbKelompokB = new JComboBox<>(new String[]{"PAUD", "TK A", "TK B"});
        JButton btnTambahB = new JButton("Daftarkan Wali Kelas Baru");
        JLabel lblInfoMulti = new JLabel("<html><small>Catatan: Menambah wali kelas baru pada kelompok yang sama "
                + "(misal 'Bu Rina (TK A 2)') otomatis memisahkan kelas, daftar siswa, materi, dan rekapnya.</small></html>");
        lblInfoMulti.setForeground(new Color(95, 110, 120));

        g2.gridy = 0; g2.gridx = 0; g2.weightx = 0; pBaru.add(new JLabel("Nama & Kelas:"), g2);
        g2.gridx = 1; g2.weightx = 1; pBaru.add(txtNamaB, g2);
        g2.gridy = 1; g2.gridx = 0; g2.weightx = 0; pBaru.add(new JLabel("Username:"), g2);
        g2.gridx = 1; g2.weightx = 1; pBaru.add(txtUserB, g2);
        g2.gridy = 2; g2.gridx = 0; g2.weightx = 0; pBaru.add(new JLabel("Password:"), g2);
        g2.gridx = 1; g2.weightx = 1; pBaru.add(txtPassB, g2);
        g2.gridy = 3; g2.gridx = 0; g2.weightx = 0; pBaru.add(new JLabel("Kelompok Usia:"), g2);
        g2.gridx = 1; g2.weightx = 1; pBaru.add(cbKelompokB, g2);
        g2.gridy = 4; g2.gridx = 1; pBaru.add(btnTambahB, g2);
        g2.gridy = 5; g2.gridx = 0; g2.gridwidth = 2; pBaru.add(lblInfoMulti, g2);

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

    // ==================== HELPER INTERNAL ====================
    private class MateriItem {
        final MateriSoal materi;

        MateriItem(MateriSoal materi) {
            this.materi = materi;
        }

        @Override
        public String toString() {
            String status = materi.isTerkunci() ? "[TERKUNCI] " : "[TERBUKA] ";
            String batas = (materi.getBatasWaktu() != null) ? " (" + fmtWaktu.format(materi.getBatasWaktu()) + ")" : "";
            return status + materi.getJudulMateri() + batas;
        }
    }

    private static class RingkasanMateriBaris {
        final String kategori;
        final String judulMateri;
        final int totalSoal;
        final int dikerjakan;
        final int benar;
        final int bintang;
        final String status;

        RingkasanMateriBaris(String kategori, String judulMateri, int totalSoal,
                             int dikerjakan, int benar, int bintang, String status) {
            this.kategori = kategori;
            this.judulMateri = judulMateri;
            this.totalSoal = totalSoal;
            this.dikerjakan = dikerjakan;
            this.benar = benar;
            this.bintang = bintang;
            this.status = status;
        }
    }
}