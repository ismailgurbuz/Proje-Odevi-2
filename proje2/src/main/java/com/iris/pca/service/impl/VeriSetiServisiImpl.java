package com.iris.pca.service.impl;

import com.iris.pca.annotation.Logla;
import com.iris.pca.annotation.PerformansIzle;
import com.iris.pca.annotation.VeriDogrula;
import com.iris.pca.annotation.ZamanOlc;
import com.iris.pca.exception.PcaHesaplamaHatasi;
import com.iris.pca.exception.VeriYuklemeHatasi;
import com.iris.pca.model.IrisOrnegi;
import com.iris.pca.model.IrisVeriSeti;
import com.iris.pca.model.OzellikIstatistigi;
import com.iris.pca.service.VeriSetiServisi;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * VeriSetiServisi arayüzünün CSV okuma, veri keşfi ve Z-Score standardizasyonu
 * gerçekleştiren implementasyonu.
 */
@Service
public class VeriSetiServisiImpl implements VeriSetiServisi {

    private static final String CLASSPATH_ONEK = "classpath:";

    @Override
    @Logla(aciklama = "Iris CSV veri setinin yüklenmesi")
    @ZamanOlc(esikMs = 300)
    @VeriDogrula
    @PerformansIzle
    public IrisVeriSeti irisVeriSetiniYukle(String kaynakYolu) {
        List<IrisOrnegi> ornekler = new ArrayList<>();
        try (BufferedReader okuyucu = okuyucuAc(kaynakYolu)) {
            String satir;
            int satirNo = 0;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                String temiz = satir.trim();
                if (temiz.isEmpty()) {
                    continue;
                }
                String[] parcalar = temiz.split(",");
                if (parcalar.length != 5) {
                    throw new VeriYuklemeHatasi(String.format(
                            "Satır %d beklenen 5 sütun yerine %d sütun içeriyor: %s",
                            satirNo, parcalar.length, temiz));
                }
                // Başlık satırını atla
                if (satirNo == 1 && baslikSatiriMi(parcalar[0])) {
                    continue;
                }
                try {
                    double sl = Double.parseDouble(parcalar[0].trim());
                    double sw = Double.parseDouble(parcalar[1].trim());
                    double pl = Double.parseDouble(parcalar[2].trim());
                    double pw = Double.parseDouble(parcalar[3].trim());
                    String tur = parcalar[4].trim();
                    ornekler.add(new IrisOrnegi(sl, sw, pl, pw, tur));
                } catch (NumberFormatException e) {
                    throw new VeriYuklemeHatasi("Satır " + satirNo + " sayısal değere dönüştürülemedi: " + temiz, e);
                }
            }
        } catch (IOException e) {
            throw new VeriYuklemeHatasi("Veri seti okunurken G/Ç hatası oluştu: " + kaynakYolu, e);
        }

        if (ornekler.isEmpty()) {
            throw new VeriYuklemeHatasi("Veri seti kaynağından hiç örnek okunamadı: " + kaynakYolu);
        }
        return new IrisVeriSeti(ornekler);
    }

    @Override
    @Logla(aciklama = "Veri setinin kapsamı ve tanımlayıcı istatistiklerin incelenmesi")
    @ZamanOlc(esikMs = 300)
    @VeriDogrula
    @PerformansIzle
    public void veriSetiniIncele(IrisVeriSeti veriSeti) {
        StringBuilder sb = new StringBuilder();
        sb.append(System.lineSeparator());
        sb.append("========================================================================================").append(System.lineSeparator());
        sb.append("1. İRİS VERİ SETİNİN KAPSAMI VE TANIMLAYICI İSTATİSTİKLER").append(System.lineSeparator());
        sb.append("========================================================================================").append(System.lineSeparator());
        sb.append(String.format("Toplam Örnek Sayısı : %d%n", veriSeti.ornekSayisi()));
        sb.append(String.format("Özellik (Öznitelik) Sayısı : %d%n", veriSeti.ozellikSayisi()));
        sb.append("Özellikler : Sepal Length (Çanak Yaprak Uzunluğu), Sepal Width (Çanak Yaprak Genişliği), ")
                .append("Petal Length (Taç Yaprak Uzunluğu), Petal Width (Taç Yaprak Genişliği) [Birim: cm]")
                .append(System.lineSeparator());

        sb.append(System.lineSeparator()).append("--- Tür (Sınıf) Dağılımı ---").append(System.lineSeparator());
        for (Map.Entry<String, Long> entry : veriSeti.turDagilimi().entrySet()) {
            double yuzde = (entry.getValue() * 100.0) / veriSeti.ornekSayisi();
            sb.append(String.format(Locale.US, "  %-18s : %3d örnek (%%%.1f)%n",
                    entry.getKey(), entry.getValue(), yuzde));
        }

        sb.append(System.lineSeparator()).append("--- Genel Özellik İstatistikleri (N=").append(veriSeti.ornekSayisi()).append(") ---").append(System.lineSeparator());
        sb.append(String.format(Locale.US, "%-22s | %8s | %8s | %10s | %10s%n",
                "Özellik", "Min", "Maks", "Ortalama", "Std. Sapma"));
        sb.append("----------------------------------------------------------------------").append(System.lineSeparator());
        for (OzellikIstatistigi ist : veriSeti.genelIstatistikler()) {
            sb.append(String.format(Locale.US, "%-22s | %8.4f | %8.4f | %10.4f | %10.4f%n",
                    ist.getOzellikAdi(), ist.getMin(), ist.getMax(), ist.getOrtalama(), ist.getStandartSapma()));
        }

        sb.append(System.lineSeparator()).append("--- Tür Bazlı Ortalama ve Standart Sapma Değerleri ---").append(System.lineSeparator());
        for (Map.Entry<String, List<OzellikIstatistigi>> entry : veriSeti.tureGoreIstatistikler().entrySet()) {
            sb.append("  * ").append(entry.getKey()).append(" (n=").append(entry.getValue().get(0).getAdet()).append("): ");
            List<OzellikIstatistigi> list = entry.getValue();
            for (int i = 0; i < list.size(); i++) {
                OzellikIstatistigi ist = list.get(i);
                if (i > 0) sb.append(", ");
                sb.append(String.format(Locale.US, "%s=%.2f±%.2f",
                        kisaOzellikAdi(ist.getOzellikAdi()), ist.getOrtalama(), ist.getStandartSapma()));
            }
            sb.append(System.lineSeparator());
        }

        sb.append(System.lineSeparator()).append("--- İlk 5 Gözlem Örneği ---").append(System.lineSeparator());
        int gosterim = Math.min(5, veriSeti.ornekSayisi());
        for (int i = 0; i < gosterim; i++) {
            sb.append("  #").append(i + 1).append(": ").append(veriSeti.getOrnekler().get(i)).append(System.lineSeparator());
        }
        sb.append("========================================================================================").append(System.lineSeparator());
        System.out.print(sb);
    }

    @Override
    @Logla(aciklama = "Z-Score standardizasyonu ile veri ön işleme")
    @ZamanOlc(esikMs = 200)
    @VeriDogrula
    @PerformansIzle
    public double[][] onIslemeUygula(IrisVeriSeti veriSeti) {
        double[][] hamMatris = veriSeti.ozellikMatrisi();
        int n = hamMatris.length;
        int p = hamMatris[0].length;
        List<OzellikIstatistigi> istatistikler = veriSeti.genelIstatistikler();

        double[][] standart = new double[n][p];
        for (int j = 0; j < p; j++) {
            double ort = istatistikler.get(j).getOrtalama();
            double std = istatistikler.get(j).getStandartSapma();
            if (std <= 1e-12) {
                throw new PcaHesaplamaHatasi("Z-Score standardizasyonu başarısız: '"
                        + istatistikler.get(j).getOzellikAdi() + "' özelliği sıfır varyansa sahip.");
            }
            for (int i = 0; i < n; i++) {
                standart[i][j] = (hamMatris[i][j] - ort) / std;
            }
        }
        return standart;
    }

    private BufferedReader okuyucuAc(String kaynakYolu) throws IOException {
        if (kaynakYolu.startsWith(CLASSPATH_ONEK)) {
            String icYol = kaynakYolu.substring(CLASSPATH_ONEK.length());
            if (icYol.startsWith("/")) {
                icYol = icYol.substring(1);
            }
            InputStream stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(icYol);
            if (stream == null) {
                throw new VeriYuklemeHatasi("Classpath üzerinde veri dosyası bulunamadı: " + kaynakYolu);
            }
            return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }

        Path path = Path.of(kaynakYolu);
        if (!Files.exists(path)) {
            throw new VeriYuklemeHatasi("Dosya sisteminde veri dosyası bulunamadı: " + kaynakYolu);
        }
        return Files.newBufferedReader(path, StandardCharsets.UTF_8);
    }

    private boolean baslikSatiriMi(String ilkHucre) {
        try {
            Double.parseDouble(ilkHucre.trim());
            return false;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private String kisaOzellikAdi(String ad) {
        if (ad.toLowerCase(Locale.ROOT).contains("sepal length")) return "SL";
        if (ad.toLowerCase(Locale.ROOT).contains("sepal width")) return "SW";
        if (ad.toLowerCase(Locale.ROOT).contains("petal length")) return "PL";
        if (ad.toLowerCase(Locale.ROOT).contains("petal width")) return "PW";
        return ad;
    }
}
