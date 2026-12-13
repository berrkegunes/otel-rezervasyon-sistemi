package gui;

import dao.MusteriDAO;
import dao.OdaDAO;
import dao.RezervasyonDAO;
import model.Musteri;
import model.Oda;
import model.Oda.OdaTipi;
import model.Rezervasyon;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class RezervasyonPanel extends JPanel {

    private final MusteriDAO musteriDAO = new MusteriDAO();
    private final OdaDAO odaDAO = new OdaDAO();
    private final RezervasyonDAO rezervasyonDAO = new RezervasyonDAO();

    private JTextField tfAd, tfSoyad, tfTc, tfTelefon, tfEmail;
    private JComboBox<String> cbOdaTipi;
    private JSpinner spKisi, spEkYatak, spGunSayisi;
    private JTextField tfGiris;
    private JLabel lblCikisTarihi, lblOdaBilgi, lblSaatBilgi, lblTemizlik, lblKapasite;
    private JComboBox<Oda> cbOdalar;

    public RezervasyonPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(musteriPanel(), BorderLayout.NORTH);
        add(odaPanel(), BorderLayout.CENTER);
        add(butonPanel(), BorderLayout.SOUTH);
    }

    private JPanel musteriPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Müşteri Bilgileri"));
        tfAd = new JTextField(20); tfSoyad = new JTextField(20);
        tfTc = new JTextField(20); tfTelefon = new JTextField(20);
        tfEmail = new JTextField(20);
        tfEmail.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent e) { mailKontrol(); }
        });
        satirEkle(p, 0, "Ad:", tfAd);
        satirEkle(p, 1, "Soyad:", tfSoyad);
        satirEkle(p, 2, "TC Kimlik:", tfTc);
        satirEkle(p, 3, "Telefon:", tfTelefon);
        satirEkle(p, 4, "E-posta:", tfEmail);
        return p;
    }

    private JPanel odaPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Oda & Rezervasyon Bilgileri"));

        cbOdaTipi = new JComboBox<>(new String[]{"SUIT", "ORTA", "EKONOMIK"});
        spKisi = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        spEkYatak = new JSpinner(new SpinnerNumberModel(0, 0, 2, 1));
        spGunSayisi = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1));
        tfGiris = new JTextField(new SimpleDateFormat("dd.MM.yyyy").format(new Date()), 15);
        tfGiris.setEditable(false);
        JButton btnTakvim = new JButton("📅");
        btnTakvim.addActionListener(e -> {
            tfGiris.setText(TakvimDialog.tarihSec(this, tfGiris.getText()));
            cikisTarihiHesapla();
            girisSaatiGuncelle();
        });
        JPanel girisPanel = new JPanel(new BorderLayout(4, 0));
        girisPanel.add(tfGiris, BorderLayout.CENTER);
        girisPanel.add(btnTakvim, BorderLayout.EAST);

        cbOdalar = new JComboBox<>();
        lblOdaBilgi = new JLabel(" ");
        lblCikisTarihi = new JLabel(" ");
        lblSaatBilgi = new JLabel("Oda seçiniz...");
        lblTemizlik = new JLabel(" ");
        lblTemizlik.setFont(new Font("Arial", Font.BOLD, 13));
        lblTemizlik.setForeground(new Color(180, 80, 0));
        lblKapasite = new JLabel(" ");
        lblKapasite.setForeground(new Color(0, 100, 180));

        cbOdaTipi.addActionListener(e -> { odalariYukle(); kisiLimitGuncelle(); });
        cbOdalar.addActionListener(e -> { odaBilgiGoster(); girisSaatiGuncelle(); });
        spKisi.addChangeListener(e -> kapasiteUyarisiGuncelle());
        spEkYatak.addChangeListener(e -> kapasiteUyarisiGuncelle());
        spGunSayisi.addChangeListener(e -> { cikisTarihiHesapla(); girisSaatiGuncelle(); });

        satirEkle(p, 0, "Oda Tipi:", cbOdaTipi);
        satirEkle(p, 1, "Kişi Sayısı:", spKisi);
        satirEkle(p, 2, "", lblKapasite);
        satirEkle(p, 3, "Ek Yatak:", spEkYatak);
        satirEkle(p, 4, "Giriş Tarihi:", girisPanel);
        satirEkle(p, 5, "Kalış Süresi (gün):", spGunSayisi);
        satirEkle(p, 6, "Çıkış Tarihi:", lblCikisTarihi);
        satirEkle(p, 7, "Odalar:", cbOdalar);
        satirEkle(p, 8, "Oda Bilgisi:", lblOdaBilgi);
        satirEkle(p, 9, "Giriş Saati:", lblSaatBilgi);
        satirEkle(p, 10, "", lblTemizlik);

        odalariYukle();
        cikisTarihiHesapla();
        kisiLimitGuncelle();
        return p;
    }

    private JPanel butonPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnYenile = new JButton("Listeyi Yenile");
        JButton btnKaydet = new JButton("Rezervasyon Kaydet");
        JButton btnTemizle = new JButton("Temizle");
        btnYenile.addActionListener(e -> odalariYukle());
        btnKaydet.addActionListener(e -> rezervasyonKaydet());
        btnTemizle.addActionListener(e -> temizle());
        p.add(btnYenile); p.add(btnTemizle); p.add(btnKaydet);
        return p;
    }

    private void satirEkle(JPanel p, int satir, String etiket, JComponent alan) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 8, 4, 8);
        gc.gridy = satir; gc.anchor = GridBagConstraints.WEST;
        gc.gridx = 0; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        JLabel lbl = new JLabel(etiket);
        lbl.setPreferredSize(new Dimension(200, 25));
        p.add(lbl, gc);
        gc.gridx = 1; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
        p.add(alan, gc);
    }

    private void mailKontrol() {
        String mail = tfEmail.getText().trim();
        if (!mail.isEmpty() && !mail.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Geçerli bir mail adresi giriniz.");
            tfEmail.requestFocus();
        }
    }

    private void cikisTarihiHesapla() {
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            LocalDate giris = LocalDate.parse(tfGiris.getText().trim(), fmt);
            int gun = (int) spGunSayisi.getValue();
            LocalDate cikis = giris.plusDays(gun);
            lblCikisTarihi.setText(cikis.format(fmt) + "  (Çıkış saati: 10:00)");
        } catch (Exception e) {
            lblCikisTarihi.setText("Geçerli giriş tarihi giriniz");
        }
    }

    private void kapasiteUyarisiGuncelle() {
        OdaTipi tip = OdaTipi.valueOf((String) cbOdaTipi.getSelectedItem());
        int ekYatak = (int) spEkYatak.getValue();
        int maxToplam = tip.getMaxKisi() + ekYatak;
        lblKapasite.setText("* Bu oda en fazla " + tip.getMaxKisi() + " kişiliktir. "
            + (ekYatak > 0 ? ekYatak + " ek yatakla max " + maxToplam + " kişi." : ""));
    }

    private void odalariYukle() {
        try {
            OdaTipi tip = OdaTipi.valueOf((String) cbOdaTipi.getSelectedItem());
            List<Oda> tumOdalar = odaDAO.tumOdalariGetir();
            cbOdalar.removeAllItems();
            for (Oda o : tumOdalar) {
                if (!o.getTip().equals(tip)) continue;
                if (!o.isDolu() && !temizlikDevamEdiyor(o)) cbOdalar.addItem(o);
            }
            kisiLimitGuncelle();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Odalar yüklenemedi: " + ex.getMessage());
        }
    }

    private boolean temizlikDevamEdiyor(Oda o) {
        if (o.getTemizlikBaslangic() == null) return false;
        try {
            java.time.LocalDateTime baslangic = java.time.LocalDateTime.parse(o.getTemizlikBaslangic());
            return java.time.LocalDateTime.now().isBefore(baslangic.plusHours(2));
        } catch (Exception e) { return false; }
    }

    private void kisiLimitGuncelle() {
        OdaTipi tip = OdaTipi.valueOf((String) cbOdaTipi.getSelectedItem());
        ((SpinnerNumberModel) spKisi.getModel()).setMaximum(tip.getMaxKisi());
        ((SpinnerNumberModel) spKisi.getModel()).setValue(Math.min((int) spKisi.getValue(), tip.getMaxKisi()));
        ((SpinnerNumberModel) spEkYatak.getModel()).setMaximum(tip.getMaxEkYatak());
        ((SpinnerNumberModel) spEkYatak.getModel()).setValue(Math.min((int) spEkYatak.getValue(), tip.getMaxEkYatak()));
        kapasiteUyarisiGuncelle();
    }

    private void girisSaatiGuncelle() {
        Oda oda = (Oda) cbOdalar.getSelectedItem();
        if (oda == null) { lblSaatBilgi.setText("Oda seçiniz..."); lblTemizlik.setText(" "); return; }
        String sonCikis = oda.getSonCikisTarihi();
        try {
            LocalDate giris = LocalDate.parse(tfGiris.getText().trim(), DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            if (sonCikis != null && sonCikis.equals(giris.toString())) {
                lblSaatBilgi.setText("<html><font color='red'><b>Giriş saati: 12:00 (temizlik sonrası)</b></font></html>");
                lblTemizlik.setText("⚠ Bu oda " + sonCikis + " tarihinde boşaldı. Temizlik yapılıyor. Giriş 12:00'dan itibaren.");
            } else {
                lblSaatBilgi.setText("<html><font color='green'><b>Giriş saati: 08:00</b></font></html>");
                lblTemizlik.setText(" ");
            }
        } catch (Exception ignored) {
            lblSaatBilgi.setText("Geçerli giriş tarihi giriniz");
            lblTemizlik.setText(" ");
        }
    }

    private void odaBilgiGoster() {
        Oda oda = (Oda) cbOdalar.getSelectedItem();
        if (oda != null) {
            lblOdaBilgi.setText(oda.getTip().getAd()
                + " | " + oda.getTip().getGunlukFiyat() + " TL/gün"
                + " | Max " + oda.getTip().getMaxKisi() + " kişi"
                + " | Ek yatak: " + oda.getTip().getMaxEkYatak() + " adet (300 TL/gün)");
        }
    }

    private void rezervasyonKaydet() {
        try {
            if (tfAd.getText().trim().isEmpty() || tfSoyad.getText().trim().isEmpty()
                    || tfTc.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ad, Soyad ve TC Kimlik zorunludur.");
                return;
            }
            String mail = tfEmail.getText().trim();
            if (!mail.isEmpty() && !mail.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
                JOptionPane.showMessageDialog(this, "Geçerli bir mail adresi giriniz.");
                tfEmail.requestFocus();
                return;
            }
            Oda seciliOda = (Oda) cbOdalar.getSelectedItem();
            if (seciliOda == null) { JOptionPane.showMessageDialog(this, "Uygun boş oda bulunamadı."); return; }
            if (temizlikDevamEdiyor(seciliOda)) {
                JOptionPane.showMessageDialog(this, "Bu oda şu anda temizlikte. Temizlik bitene kadar rezervasyon yapılamaz.");
                return;
            }

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            LocalDate giris = LocalDate.parse(tfGiris.getText().trim(), fmt);
            int gun = (int) spGunSayisi.getValue();
            LocalDate cikis = giris.plusDays(gun);
            int kisi = (int) spKisi.getValue();
            int ekYatak = (int) spEkYatak.getValue();
            OdaTipi tip = seciliOda.getTip();

            if (kisi > tip.getMaxKisi() + ekYatak) {
                JOptionPane.showMessageDialog(this, "Bu oda " + tip.getMaxKisi() + " kişiliktir. "
                    + ekYatak + " ek yatakla maksimum " + (tip.getMaxKisi() + ekYatak) + " kişi kalabilir.");
                return;
            }

            Musteri musteri = musteriDAO.musteriGetirByTc(tfTc.getText().trim());
            if (musteri == null) {
                musteri = new Musteri(tfAd.getText().trim(), tfSoyad.getText().trim(),
                        tfTc.getText().trim(), tfTelefon.getText().trim(), mail);
                musteri.setMusteriId(musteriDAO.musteriEkle(musteri));
            }

            boolean temizlikVarMi = seciliOda.getSonCikisTarihi() != null
                && seciliOda.getSonCikisTarihi().equals(giris.toString());
            String girisSaati = temizlikVarMi ? "12:00" : "08:00";
            double toplamTahmini = tip.getGunlukFiyat() * gun + ekYatak * 300.0 * gun;

            int onay = JOptionPane.showConfirmDialog(this,
                    "Rezervasyonu kaydetmek istiyor musunuz?\n"
                    + "Oda: " + seciliOda.getOdaNo() + " (" + tip.getAd() + ")\n"
                    + "Giriş: " + giris.format(fmt) + " saat " + girisSaati + "\n"
                    + "Çıkış: " + cikis.format(fmt) + " saat 10:00\n"
                    + "Kalış: " + gun + " gün\n"
                    + "Tahmini ücret (büfe hariç): " + String.format("%.2f", toplamTahmini) + " TL",
                    "Rezervasyon Onayı", JOptionPane.YES_NO_OPTION);
            if (onay != JOptionPane.YES_OPTION) {
                return;
            }

            Rezervasyon r = new Rezervasyon(musteri.getMusteriId(), seciliOda.getOdaId(),
                    kisi, ekYatak, giris.toString(), cikis.toString());
            rezervasyonDAO.rezervasyonEkle(r);
            odaDAO.odaDurumGuncelle(seciliOda.getOdaId(), true);
            odaDAO.temizlikBaslangicGuncelle(seciliOda.getOdaId(), null);

            JOptionPane.showMessageDialog(this,
                "Rezervasyon kaydedildi!\n"
                + "Oda: " + seciliOda.getOdaNo() + " (" + tip.getAd() + ")\n"
                + "Giriş: " + giris.format(fmt) + " saat " + girisSaati + "\n"
                + "Çıkış: " + cikis.format(fmt) + " saat 10:00\n"
                + "Kalış: " + gun + " gün\n"
                + "Tahmini ücret (büfe hariç): " + String.format("%.2f", toplamTahmini) + " TL");
            temizle();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }

    private void temizle() {
        tfAd.setText(""); tfSoyad.setText(""); tfTc.setText("");
        tfTelefon.setText(""); tfEmail.setText("");
        spKisi.setValue(1); spEkYatak.setValue(0); spGunSayisi.setValue(1);
        tfGiris.setText(new SimpleDateFormat("dd.MM.yyyy").format(new Date()));
        lblTemizlik.setText(" ");
        cikisTarihiHesapla();
        odalariYukle();
    }
}
