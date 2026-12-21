package hootiesnestpbo;

import config.KoneksiDB;
import view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class HootiesNestPBO {
    public static void main(String[] args) {
        // 1. Paksa encoding UTF-8 agar ikon emoji (⭐) dan karakter khusus tidak rusak
        System.setProperty("file.encoding", "UTF-8");

        // 2. Gunakan Look & Feel sistem agar tampilan modern & rapi
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Gagal mengatur Look and Feel: " + e.getMessage());
        }

        // 3. Inisialisasi database SQLite & data awal (method dari Anggota 2)
// Sesudah:
        KoneksiDB.inisialisasiDatabase();
        // 4. Jalankan GUI pada Event Dispatch Thread (Thread-Safe Swing)
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}