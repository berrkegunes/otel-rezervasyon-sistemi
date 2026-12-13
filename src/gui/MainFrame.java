package gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Otel Rezervasyon Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Rezervasyon Yap", new RezervasyonPanel());
        tabs.addTab("Çıkış & Fiyatlandırma", new CikisPanel());
        tabs.addTab("Odalar", new OdaListePanel());

        add(tabs);
        setVisible(true);
    }
}
