package com.iris.pca.metrics;

import com.iris.pca.model.MetodPerformansMetrigi;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AOP tarafından yakalanan metod çağrılarının performans metriklerini
 * thread-safe biçimde toplar ve raporlar.
 */
@Component
public class PerformansMetrikToplayici {

    private final ConcurrentHashMap<String, MetodPerformansMetrigi> metrikler = new ConcurrentHashMap<>();

    public void kaydet(String metodAdi, long sureNs, long bellekDegisimiByte, boolean basarili, String hataMesaji) {
        metrikler.computeIfAbsent(metodAdi, MetodPerformansMetrigi::new)
                .kayitEkle(sureNs, bellekDegisimiByte, basarili, hataMesaji);
    }

    public List<MetodPerformansMetrigi> tumMetrikleriGetir() {
        List<MetodPerformansMetrigi> liste = new ArrayList<>(metrikler.values());
        liste.sort(Comparator.comparingDouble(MetodPerformansMetrigi::getToplamSureMs).reversed());
        return liste;
    }

    public MetodPerformansMetrigi metodMetrigiGetir(String metodAdi) {
        return metrikler.get(metodAdi);
    }

    public void sifirla() {
        metrikler.clear();
    }

    public String ozetRaporuOlustur() {
        List<MetodPerformansMetrigi> liste = tumMetrikleriGetir();
        StringBuilder sb = new StringBuilder();
        String cizgi = "=".repeat(118);
        sb.append(cizgi).append(System.lineSeparator());
        sb.append("AOP PERFORMANS METRİKLERİ ÖZET RAPORU").append(System.lineSeparator());
        sb.append(cizgi).append(System.lineSeparator());
        sb.append(String.format(Locale.US,
                "%-40s | %6s | %8s | %6s | %10s | %10s | %10s | %10s%n",
                "Metod Adı", "Çağrı", "Başarılı", "Hatalı", "Toplam(ms)", "Ort(ms)", "Min(ms)", "Maks(ms)"));
        sb.append("-".repeat(118)).append(System.lineSeparator());

        long toplamCagri = 0;
        long toplamBasarili = 0;
        long toplamHatali = 0;
        double genelToplamMs = 0.0;

        for (MetodPerformansMetrigi m : liste) {
            toplamCagri += m.getCagriSayisi();
            toplamBasarili += m.getBasariliSayisi();
            toplamHatali += m.getHataliSayisi();
            genelToplamMs += m.getToplamSureMs();

            sb.append(String.format(Locale.US,
                    "%-40s | %6d | %8d | %6d | %10.3f | %10.3f | %10.3f | %10.3f%n",
                    metodAdiniKisalt(m.getMetodAdi(), 40),
                    m.getCagriSayisi(),
                    m.getBasariliSayisi(),
                    m.getHataliSayisi(),
                    m.getToplamSureMs(),
                    m.getOrtalamaSureMs(),
                    m.getMinSureMs(),
                    m.getMaksSureMs()));
        }

        sb.append("-".repeat(118)).append(System.lineSeparator());
        sb.append(String.format(Locale.US,
                "TOPLAM: %d metod, %d çağrı (%d başarılı, %d hatalı), ölçülen toplam süre: %.3f ms%n",
                liste.size(), toplamCagri, toplamBasarili, toplamHatali, genelToplamMs));
        sb.append(cizgi).append(System.lineSeparator());
        return sb.toString();
    }

    public void raporuDosyayaKaydet(String dosyaYolu) {
        try {
            Path path = Path.of(dosyaYolu);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, ozetRaporuOlustur(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Performans raporu dosyaya yazılamadı: " + dosyaYolu, e);
        }
    }

    private String metodAdiniKisalt(String ad, int maksUzunluk) {
        if (ad.length() <= maksUzunluk) {
            return ad;
        }
        return "..." + ad.substring(ad.length() - maksUzunluk + 3);
    }
}
