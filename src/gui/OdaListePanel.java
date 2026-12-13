package gui;

import dao.MusteriDAO;
import dao.OdaDAO;
import dao.RezervasyonDAO;
import model.Musteri;
import model.Oda;
import model.Rezervasyon;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class OdaListePanel extends JPanel {

    private final OdaDAO odaDAO = new OdaDAO();
    private final RezervasyonDAO rezervasyonDAO = new RezervasyonDAO();
    private final MusteriDAO musteriDAO = new MusteriDAO();
    private DefaultTableModel tableModel;
    private JComboBox<String> cbFiltre;
    private List<Oda> mevcutOdalar = new ArrayList<>();

    public OdaListePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] kolonlar = {"Oda No", "Tip", "Standart Kapasite", "Ek Yatakla Max", "Günlük Fiyat", "Ek Yatak", "Durum"};
        tableModel = new DefaultTableModel(kolonlar, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tablo = new JTable(tableModel);
        tablo.setRowHeight(40);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.getColumnModel().getColumn(0).setPreferredWidth(60);
        tablo.getColumnModel().getColumn(1).setPreferredWidth(100);
        tablo.getColumnModel().getColumn(2).setPreferredWidth(130);
        tablo.getColumnModel().getColumn(3).setPreferredWidth(130);
        tablo.getColumnModel().getColumn(4).setPreferredWidth(100);
        tablo.getColumnModel().getColumn(5).setPreferredWidth(80);
        tablo.getColumnModel().getColumn(6).setPreferredWidth(200);

        tablo.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                String v = String.valueOf(val);
                if ("DOLU".equals(v)) {
                    setForeground(Color.RED);
                } else if (v.contains("Temizlik")) {
                    setForeground(new Color(180, 80, 0));
                } else {
                    setForeground(new Color(0, 130, 0));
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return this;
            }
        });

        tablo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tablo.getSelectedRow();
                if (row >= 0 && row < mevcutOdalar.size()) {
                    odaDetayGoster(mevcutOdalar.get(row));
                }
            }
        });

        JScrollPane sp = new JScrollPane(tablo);
        sp.setBorder(new TitledBorder("Tüm Odalar"));

        JPanel ustPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cbFiltre = new JComboBox<>(new String[]{"Tüm Odalar", "Boş Odalar", "Dolu Odalar"});
        JButton btnYenile = new JButton("Yenile");
        cbFiltre.addActionListener(e -> odalariYukle());
        btnYenile.addActionListener(e -> odalariYukle());
        ustPanel.add(new JLabel("Filtre:"));
        ustPanel.add(cbFiltre);
        ustPanel.add(btnYenile);

        add(ustPanel, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        odalariYukle();

        // Her saniye geri sayımı güncelle
        new Timer(1000, e -> odalariYukle()).start();
    }

    private long kalanSaniye(Oda o) {
        if (o.isDolu() || o.getTemizlikBaslangic() == null) return -1;
        try {
            LocalDateTime baslangic = LocalDateTime.parse(o.getTemizlikBaslangic());
            LocalDateTime bitis = baslangic.plusHours(2);
            long kalan = ChronoUnit.SECONDS.between(LocalDateTime.now(), bitis);
            return kalan > 0 ? kalan : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    private String durumHesapla(Oda o) {
        long kalan = kalanSaniye(o);
        if (kalan >= 0) {
            long saat = kalan / 3600;
            long dakika = (kalan % 3600) / 60;
            long saniye = kalan % 60;
            return String.format("<html><center>Temizlik Yapılıyor<br>(%02d:%02d:%02d)</center></html>", saat, dakika, saniye);
        }
        return o.isDolu() ? "DOLU" : "BOŞ";
    }

    private void odalariYukle() {
        try {
            List<Oda> odalar = odaDAO.tumOdalariGetir();
            tableModel.setRowCount(0);
            mevcutOdalar = new ArrayList<>();
            String filtre = (String) cbFiltre.getSelectedItem();

            for (Oda o : odalar) {
                boolean temizlik = kalanSaniye(o) >= 0;
                String durum = durumHesapla(o);

                if ("Boş Odalar".equals(filtre) && o.isDolu()) continue;
                if ("Dolu Odalar".equals(filtre) && (!o.isDolu() || temizlik)) continue;

                mevcutOdalar.add(o);
                tableModel.addRow(new Object[]{
                    o.getOdaNo(),
                    o.getTip().getAd(),
                    o.getTip().getMaxKisi() + " kişi",
                    o.getTip().getRezervasyonMaxKisi() + " kişi",
                    o.getTip().getGunlukFiyat() + " TL",
                    o.getTip().getMaxEkYatak() + " adet",
                    durum
                });
            }
        } catch (Exception ex) {
            // sessiz hata - timer sürekli çalışıyor
        }
    }

    private void odaDetayGoster(Oda oda) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("Oda No  : ").append(oda.getOdaNo()).append("\n");
            sb.append("Tip     : ").append(oda.getTip().getAd()).append("\n");
            sb.append("Fiyat   : ").append(oda.getTip().getGunlukFiyat()).append(" TL/gün\n");
            sb.append("Kapasite: ").append(oda.getTip().getMaxKisi()).append(" kişi");
            sb.append(" (ek yatakla max ").append(oda.getTip().getRezervasyonMaxKisi()).append(" kişi)\n\n");

            long kalan = kalanSaniye(oda);
            if (kalan >= 0) {
                long saat = kalan / 3600;
                long dakika = (kalan % 3600) / 60;
                long saniye = kalan % 60;
                sb.append("Durum   : Temizlik Yapılıyor\n");
                sb.append(String.format("Kalan   : %02d:%02d:%02d\n", saat, dakika, saniye));
                sb.append("Giriş   : Temizlik bittikten sonra (saat 12:00'dan itibaren) yapılabilir.\n");
            } else if (!oda.isDolu()) {
                sb.append("Durum   : BOŞ\n");
                sb.append("Giriş   : 08:00'dan itibaren\n");
            } else {
                Rezervasyon r = rezervasyonDAO.aktifRezervasyonGetirByOdaId(oda.getOdaId());
                if (r != null) {
                    Musteri m = musteriDAO.tumMusterileriGetir().stream()
                        .filter(x -> x.getMusteriId() == r.getMusteriId())
                        .findFirst().orElse(null);
                    sb.append("Durum   : DOLU\n\n");
                    sb.append("=== MÜŞTERİ ===\n");
                    if (m != null) {
                        sb.append("Ad Soyad: ").append(m.getAd()).append(" ").append(m.getSoyad()).append("\n");
                        sb.append("TC      : ").append(m.getTcKimlik()).append("\n");
                        sb.append("Telefon : ").append(m.getTelefon()).append("\n");
                    }
                    sb.append("\n=== KONAKLAMA ===\n");
                    sb.append("Giriş   : ").append(r.getGirisTarihi()).append("\n");
                    sb.append("Çıkış   : ").append(r.getCikisTarihi()).append("\n");
                    sb.append("Süre    : ").append(r.getGunSayisi()).append(" gün\n");
                    sb.append("Kişi    : ").append(r.getKisiSayisi()).append("\n");
                    sb.append("Ek Yatak: ").append(r.getEkYatakSayisi()).append("\n");
                    try {
                        LocalDate cikis = LocalDate.parse(r.getCikisTarihi());
                        long kalanGun = ChronoUnit.DAYS.between(LocalDate.now(), cikis);
                        if (kalanGun > 0)
                            sb.append("\nÇıkışa kalan: ").append(kalanGun).append(" gün\n");
                        else if (kalanGun == 0)
                            sb.append("\nBugün çıkış yapacak!\n");
                    } catch (Exception ignored) {}
                }
            }

            JTextArea ta = new JTextArea(sb.toString());
            ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
            ta.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(ta);
            scrollPane.setPreferredSize(new Dimension(380, 300));
            JOptionPane.showMessageDialog(this, scrollPane, "Oda " + oda.getOdaNo() + " Detayı", JOptionPane.PLAIN_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }
}
