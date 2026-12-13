package gui;

import dao.BufeDAO;
import dao.MusteriDAO;
import dao.OdaDAO;
import dao.RezervasyonDAO;
import model.BufeKullanim;
import model.BufeKullanim.UrunTipi;
import model.Musteri;
import model.Oda;
import model.Rezervasyon;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

public class CikisPanel extends JPanel {

    private final OdaDAO odaDAO = new OdaDAO();
    private final RezervasyonDAO rezervasyonDAO = new RezervasyonDAO();
    private final MusteriDAO musteriDAO = new MusteriDAO();
    private final BufeDAO bufeDAO = new BufeDAO();

    private JComboBox<Oda> cbDoluOdalar;
    private JTextArea taDetay;
    private JSpinner spGazli, spKahve, spSu;
    private JLabel lblToplam;
    private JLabel lblBufeToplam;
    private Rezervasyon aktifRezervasyon;
    private Oda aktifOda;
    private Musteri aktifMusteri;

    public CikisPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(odaSecPanel(), BorderLayout.NORTH);
        add(ortaPanel(), BorderLayout.CENTER);
        add(altPanel(), BorderLayout.SOUTH);
    }

    private JPanel odaSecPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBorder(new TitledBorder("Çıkış Yapılacak Oda"));
        cbDoluOdalar = new JComboBox<>();
        JButton btnYukle = new JButton("Odaları Yükle");
        JButton btnSec = new JButton("Oda Seç");
        btnYukle.addActionListener(e -> doluOdalariYukle());
        btnSec.addActionListener(e -> odaSec());
        p.add(new JLabel("Dolu Oda:")); p.add(cbDoluOdalar);
        p.add(btnYukle); p.add(btnSec);
        return p;
    }

    private JPanel ortaPanel() {
        JPanel p = new JPanel(new GridLayout(1, 2, 10, 0));

        taDetay = new JTextArea();
        taDetay.setEditable(false);
        taDetay.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane sp = new JScrollPane(taDetay);
        sp.setBorder(new TitledBorder("Rezervasyon Detayı"));

        JPanel bufePanel = new JPanel(new GridLayout(6, 2, 8, 8));
        bufePanel.setBorder(new TitledBorder("Büfe Kullanımı Ekle"));
        spGazli = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
        spKahve = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
        spSu = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
        lblBufeToplam = new JLabel("Büfe Toplam: 0.00 TL");
        lblBufeToplam.setFont(new Font("Arial", Font.BOLD, 12));
        lblBufeToplam.setForeground(new Color(0, 100, 0));

        javax.swing.event.ChangeListener bufeListener = e -> bufeToplaminiGuncelle();
        spGazli.addChangeListener(bufeListener);
        spKahve.addChangeListener(bufeListener);
        spSu.addChangeListener(bufeListener);

        bufePanel.add(new JLabel("Gazlı İçecek (25 TL):")); bufePanel.add(spGazli);
        bufePanel.add(new JLabel("Kahve Türevleri (20 TL):")); bufePanel.add(spKahve);
        bufePanel.add(new JLabel("Su (10 TL):")); bufePanel.add(spSu);
        bufePanel.add(lblBufeToplam);
        JButton btnBufeEkle = new JButton("Büfe Ekle");
        btnBufeEkle.addActionListener(e -> bufeEkle());
        bufePanel.add(btnBufeEkle);

        p.add(sp);
        p.add(bufePanel);
        return p;
    }

    private JPanel altPanel() {
        JPanel p = new JPanel(new BorderLayout());
        lblToplam = new JLabel("Toplam: -", SwingConstants.RIGHT);
        lblToplam.setFont(new Font("Arial", Font.BOLD, 16));
        JButton btnCikis = new JButton("Çıkış Yap & Hesap Kes");
        btnCikis.setBackground(new Color(220, 50, 50));
        btnCikis.setForeground(Color.BLACK);
        btnCikis.setOpaque(true);
        btnCikis.setBorderPainted(false);
        btnCikis.addActionListener(e -> cikisYap());
        p.add(lblToplam, BorderLayout.CENTER);
        p.add(btnCikis, BorderLayout.EAST);
        return p;
    }

    private void doluOdalariYukle() {
        try {
            List<Oda> odalar = odaDAO.tumOdalariGetir();
            cbDoluOdalar.removeAllItems();
            for (Oda o : odalar) {
                if (o.isDolu()) cbDoluOdalar.addItem(o);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }

    private void odaSec() {
        Oda oda = (Oda) cbDoluOdalar.getSelectedItem();
        if (oda == null) { JOptionPane.showMessageDialog(this, "Oda seçiniz."); return; }
        try {
            aktifRezervasyon = rezervasyonDAO.aktifRezervasyonGetirByOdaId(oda.getOdaId());
            if (aktifRezervasyon == null) {
                JOptionPane.showMessageDialog(this, "Bu odaya ait aktif rezervasyon bulunamadı.");
                return;
            }
            aktifOda = oda;
            aktifMusteri = musteriDAO.tumMusterileriGetir().stream()
                .filter(x -> x.getMusteriId() == aktifRezervasyon.getMusteriId())
                .findFirst().orElse(null);
            detayGoster(oda);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }

    private void detayGoster(Oda oda) throws Exception {
        long gun = aktifRezervasyon.getGunSayisi();
        double odaUcreti = oda.getTip().getGunlukFiyat() * gun;
        double ekYatakUcreti = aktifRezervasyon.getEkYatakSayisi() * 300.0 * gun;
        List<BufeKullanim> bufeler = bufeDAO.rezervasyonaBufeGetir(aktifRezervasyon.getRezervasyonId());
        double bufeUcreti = bufeDAO.toplamBufeTutari(aktifRezervasyon.getRezervasyonId());
        double toplam = odaUcreti + ekYatakUcreti + bufeUcreti;

        StringBuilder sb = new StringBuilder();
        sb.append("=== REZERVASYON BİLGİSİ ===\n");
        if (aktifMusteri != null) sb.append("Müşteri: ").append(aktifMusteri.getAd()).append(" ").append(aktifMusteri.getSoyad()).append("\n");
        sb.append("Oda No: ").append(oda.getOdaNo()).append(" (").append(oda.getTip().getAd()).append(")\n");
        sb.append("Giriş: ").append(aktifRezervasyon.getGirisTarihi()).append("\n");
        sb.append("Çıkış: ").append(aktifRezervasyon.getCikisTarihi()).append("\n");
        sb.append("Gün Sayısı: ").append(gun).append("\n");
        sb.append("Kişi Sayısı: ").append(aktifRezervasyon.getKisiSayisi()).append("\n");
        sb.append("Ek Yatak: ").append(aktifRezervasyon.getEkYatakSayisi()).append("\n\n");
        sb.append("=== HESAP ===\n");
        sb.append(String.format("Oda Ücreti: %.2f TL\n", odaUcreti));
        sb.append(String.format("Ek Yatak Ücreti: %.2f TL\n", ekYatakUcreti));
        if (!bufeler.isEmpty()) {
            sb.append("\n=== BÜFE ===\n");
            for (BufeKullanim b : bufeler) {
                sb.append(String.format("%s x %d = %.2f TL\n",
                        b.getUrunTipi().getAd(), b.getAdet(), b.getToplam()));
            }
            sb.append(String.format("Büfe Toplam: %.2f TL\n", bufeUcreti));
        } else {
            sb.append("Büfe: Yok\n");
        }
        sb.append("\n");
        sb.append(String.format("TOPLAM: %.2f TL\n", toplam));

        taDetay.setText(sb.toString());
        lblToplam.setText(String.format("Toplam: %.2f TL", toplam));
    }

    private void bufeToplaminiGuncelle() {
        double anlık = (int) spGazli.getValue() * 25.0
                     + (int) spKahve.getValue() * 20.0
                     + (int) spSu.getValue() * 10.0;
        lblBufeToplam.setText(String.format("Büfe Toplam: %.2f TL", anlık));
    }

    private void bufeEkle() {
        if (aktifRezervasyon == null) { JOptionPane.showMessageDialog(this, "Önce oda seçiniz."); return; }
        try {
            int gazli = (int) spGazli.getValue();
            int kahve = (int) spKahve.getValue();
            int su = (int) spSu.getValue();
            if (gazli > 0) bufeDAO.bufeEkle(new BufeKullanim(aktifRezervasyon.getRezervasyonId(), UrunTipi.GAZLI_ICECEK, gazli));
            if (kahve > 0) bufeDAO.bufeEkle(new BufeKullanim(aktifRezervasyon.getRezervasyonId(), UrunTipi.KAHVE, kahve));
            if (su > 0) bufeDAO.bufeEkle(new BufeKullanim(aktifRezervasyon.getRezervasyonId(), UrunTipi.SU, su));
            spGazli.setValue(0); spKahve.setValue(0); spSu.setValue(0);
            if (aktifOda != null) detayGoster(aktifOda);
            JOptionPane.showMessageDialog(this, "Büfe kullanımı eklendi.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }

    private void cikisYap() {
        if (aktifRezervasyon == null) { JOptionPane.showMessageDialog(this, "Önce oda seçiniz."); return; }
        int onay = JOptionPane.showConfirmDialog(this,
                "Çıkış işlemi onaylanıyor. Devam edilsin mi?", "Çıkış Onayı", JOptionPane.YES_NO_OPTION);
        if (onay != JOptionPane.YES_OPTION) return;

        try {
            long gun = aktifRezervasyon.getGunSayisi();
            double odaUcreti = aktifOda.getTip().getGunlukFiyat() * gun;
            double ekYatakUcreti = aktifRezervasyon.getEkYatakSayisi() * 300.0 * gun;
            List<BufeKullanim> bufeler = bufeDAO.rezervasyonaBufeGetir(aktifRezervasyon.getRezervasyonId());
            double bufeUcreti = bufeDAO.toplamBufeTutari(aktifRezervasyon.getRezervasyonId());
            double toplam = odaUcreti + ekYatakUcreti + bufeUcreti;

            String cikisTarihi = aktifRezervasyon.getCikisTarihi();
            rezervasyonDAO.rezervasyonKapat(aktifRezervasyon.getRezervasyonId());
            odaDAO.odaDurumGuncelle(aktifRezervasyon.getOdaId(), false);
            odaDAO.temizlikBaslangicGuncelle(aktifRezervasyon.getOdaId(), LocalDateTime.now().toString());

            faturaGoster(gun, odaUcreti, ekYatakUcreti, bufeler, bufeUcreti, toplam);

            aktifRezervasyon = null; aktifOda = null; aktifMusteri = null;
            taDetay.setText("");
            lblToplam.setText("Toplam: -");
            doluOdalariYukle();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }

    private void faturaGoster(long gun, double odaUcreti, double ekYatakUcreti,
                               List<BufeKullanim> bufeler, double bufeUcreti, double toplam) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════╗\n");
        sb.append("║         OTEL REZERVASYON SİSTEMİ     ║\n");
        sb.append("║                 FATURA               ║\n");
        sb.append("╠══════════════════════════════════════╣\n");
        if (aktifMusteri != null) {
            sb.append(String.format("  Müşteri : %s %s\n", aktifMusteri.getAd(), aktifMusteri.getSoyad()));
            sb.append(String.format("  TC      : %s\n", aktifMusteri.getTcKimlik()));
        }
        sb.append(String.format("  Oda No  : %d (%s)\n", aktifOda.getOdaNo(), aktifOda.getTip().getAd()));
        sb.append(String.format("  Giriş   : %s\n", aktifRezervasyon.getGirisTarihi()));
        sb.append(String.format("  Çıkış   : %s\n", aktifRezervasyon.getCikisTarihi()));
        sb.append(String.format("  Süre    : %d gün\n", gun));
        sb.append("  ──────────────────────────────────\n");
        sb.append(String.format("  Oda ücreti    : %6.2f TL  (%d gün x %.0f TL)\n",
            odaUcreti, gun, aktifOda.getTip().getGunlukFiyat()));
        if (aktifRezervasyon.getEkYatakSayisi() > 0)
            sb.append(String.format("  Ek yatak      : %6.2f TL  (%d yatak x %d gün x 300 TL)\n",
                ekYatakUcreti, aktifRezervasyon.getEkYatakSayisi(), gun));
        if (!bufeler.isEmpty()) {
            sb.append("  Büfe:\n");
            for (BufeKullanim b : bufeler) {
                sb.append(String.format("    %-20s: %3d x %5.0f = %6.2f TL\n",
                    b.getUrunTipi().getAd(), b.getAdet(), b.getUrunTipi().getFiyat(), b.getToplam()));
            }
            sb.append(String.format("    Büfe Toplam: %6.2f TL\n", bufeUcreti));
        } else {
            sb.append("  Büfe: Yok\n");
        }
        sb.append("  ──────────────────────────────────\n");
        sb.append(String.format("  GENEL TOPLAM  : %6.2f TL\n", toplam));
        sb.append("╚══════════════════════════════════════╝\n");
        sb.append(String.format("  Tarih: %s\n", LocalDate.now()));

        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ta.setEditable(false);
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(450, 400));
        JOptionPane.showMessageDialog(this, sp, "Fatura", JOptionPane.PLAIN_MESSAGE);
    }
}
