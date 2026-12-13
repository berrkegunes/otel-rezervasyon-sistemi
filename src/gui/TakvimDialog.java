package gui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TakvimDialog extends JDialog {

    private LocalDate seciliTarih;
    private int yil, ay;
    private JLabel lblBaslik;
    private JPanel gunPanel;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String[] AYLAR = {"Ocak","Şubat","Mart","Nisan","Mayıs","Haziran",
            "Temmuz","Ağustos","Eylül","Ekim","Kasım","Aralık"};

    public TakvimDialog(Frame owner, LocalDate baslangic) {
        super(owner, "Tarih Seç", true);
        seciliTarih = baslangic != null ? baslangic : LocalDate.now();
        yil = seciliTarih.getYear();
        ay = seciliTarih.getMonthValue();
        setLayout(new BorderLayout(5, 5));
        add(navPanel(), BorderLayout.NORTH);
        gunPanel = new JPanel(new GridLayout(7, 7, 2, 2));
        add(gunPanel, BorderLayout.CENTER);
        takvimCiz();
        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel navPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JButton btnGeri = new JButton("<");
        JButton btnIleri = new JButton(">");
        lblBaslik = new JLabel("", SwingConstants.CENTER);
        btnGeri.addActionListener(e -> { ay--; if (ay < 1) { ay = 12; yil--; } takvimCiz(); });
        btnIleri.addActionListener(e -> { ay++; if (ay > 12) { ay = 1; yil++; } takvimCiz(); });
        p.add(btnGeri, BorderLayout.WEST);
        p.add(lblBaslik, BorderLayout.CENTER);
        p.add(btnIleri, BorderLayout.EAST);
        return p;
    }

    private void takvimCiz() {
        lblBaslik.setText(AYLAR[ay - 1] + " " + yil);
        gunPanel.removeAll();
        String[] gunler = {"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"};
        for (String g : gunler) {
            JLabel lbl = new JLabel(g, SwingConstants.CENTER);
            lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
            gunPanel.add(lbl);
        }
        LocalDate ilkGun = LocalDate.of(yil, ay, 1);
        int bosluk = ilkGun.getDayOfWeek().getValue() - 1;
        for (int i = 0; i < bosluk; i++) gunPanel.add(new JLabel(""));
        int sonGun = ilkGun.lengthOfMonth();
        for (int g = 1; g <= sonGun; g++) {
            final int gun = g;
            JButton btn = new JButton(String.valueOf(g));
            btn.setMargin(new Insets(2, 2, 2, 2));
            LocalDate tarih = LocalDate.of(yil, ay, g);
            if (tarih.equals(seciliTarih)) {
                btn.setBackground(new Color(70, 130, 180));
                btn.setForeground(Color.WHITE);
            }
            btn.addActionListener(e -> {
                seciliTarih = LocalDate.of(yil, ay, gun);
                dispose();
            });
            gunPanel.add(btn);
        }
        gunPanel.revalidate();
        gunPanel.repaint();
        pack();
    }

    public static String tarihSec(Component parent, String mevcutTarih) {
        LocalDate baslangic = LocalDate.now();
        try {
            baslangic = LocalDate.parse(mevcutTarih, FMT);
        } catch (Exception ignored) {}
        Frame frame = (Frame) SwingUtilities.getWindowAncestor(parent);
        TakvimDialog d = new TakvimDialog(frame, baslangic);
        d.setVisible(true);
        return d.seciliTarih != null ? d.seciliTarih.format(FMT) : mevcutTarih;
    }
}
