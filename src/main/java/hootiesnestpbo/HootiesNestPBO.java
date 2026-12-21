package hootiesnestpbo;

import config.KoneksiDB;
import java.nio.charset.StandardCharsets;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.MainFrame;

/**
 * Kelas Utama (Main Class) - Entry point aplikasi Hootie's Nest.
 */
public class HootiesNestPBO {
    public static void main(String[] args) {
        // Memastikan encoding UTF-8 aktif agar ikon/emoji tampil rapi di lintas perangkat
        System.setProperty("file.encoding", StandardCharsets.UTF_8.name());

        // Inisialisasi database SQLite (buat tabel & data bawaan jika belum ada)
        KoneksiDB.inisialisasiDatabase();

        try {
            // Mengatur Look and Feel mengikuti tema sistem operasi pengguna
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        // Instansiasi Objek: Membuat objek MainFrame di dalam Event Dispatch Thread (EDT) Swing
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}