import db.DatabaseSetup;
import gui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            DatabaseSetup.kur();
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new MainFrame();
                }
            });
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Uygulama başlatılamadı: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
