package com.iris.pca;

import com.iris.pca.config.UygulamaKonfigurasyonu;
import com.iris.pca.metrics.PerformansMetrikToplayici;
import com.iris.pca.model.IrisOrnegi;
import com.iris.pca.model.IrisVeriSeti;
import com.iris.pca.model.MetodPerformansMetrigi;
import com.iris.pca.model.PcaSonucu;
import com.iris.pca.service.GorsellestirmeServisi;
import com.iris.pca.service.PcaAnalizServisi;
import com.iris.pca.service.VeriSetiServisi;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Iris veri seti üzerinde PCA analizi ve Spring AOP tabanlı izleme, loglama,
 * veri doğrulama, hata yönetimi ve performans analizi uygulamasının giriş noktası.
 */
public class Main {

    public static void main(String[] args) {
        boolean noGui = Arrays.asList(args).contains("--no-gui");

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(UygulamaKonfigurasyonu.class)) {

            VeriSetiServisi veriSetiServisi = context.getBean(VeriSetiServisi.class);
            PcaAnalizServisi pcaAnalizServisi = context.getBean(PcaAnalizServisi.class);
            GorsellestirmeServisi gorsellestirmeServisi = context.getBean(GorsellestirmeServisi.class);
            PerformansMetrikToplayici metrikToplayici = context.getBean(PerformansMetrikToplayici.class);

            System.out.println("========================================================================================");
            System.out.println("İRİS VERİ SETİ ÜZERİNDE PCA VE AOP İLE PERFORMANS/LOG/HATA YÖNETİMİ UYGULAMASI");
            System.out.println("========================================================================================");
            System.out.printf("Spring AOP Proxy Kontrolü -> VeriSetiServisi: %s | PcaAnalizServisi: %s | GorsellestirmeServisi: %s%n",
                    AopUtils.isAopProxy(veriSetiServisi),
                    AopUtils.isAopProxy(pcaAnalizServisi),
                    AopUtils.isAopProxy(gorsellestirmeServisi));

            // 1. Veri setini yükle
            IrisVeriSeti veriSeti = veriSetiServisi.irisVeriSetiniYukle("classpath:data/iris.csv");

            // 2. Veri setinin kapsamını incele
            veriSetiServisi.veriSetiniIncele(veriSeti);

            // 3. Ön işleme (Z-Score standardizasyonu)
            double[][] standartMatris = veriSetiServisi.onIslemeUygula(veriSeti);
            onIslemeOzetiniYazdir(standartMatris);

            // 4. Kovaryans matrisi hesapla (Spring proxy üzerinden ayrı adım olarak çağrılır)
            double[][] kovaryansMatrisi = pcaAnalizServisi.kovaryansMatrisiHesapla(standartMatris);

            // 5. PCA uygula (k = 2 temel bileşene indirgeme)
            PcaSonucu pcaSonucu = pcaAnalizServisi.pcaUygula(veriSeti, standartMatris, kovaryansMatrisi, 2);
            pcaSonuclariniYazdir(pcaSonucu);

            // 6. Sonuçları CSV ve PNG grafikler olarak dışa aktar
            pcaAnalizServisi.sonuclariCsvOlarakKaydet(pcaSonucu, "output/iris_pca_sonuclari.csv");
            gorsellestirmeServisi.pcaDagilimGrafigiOlustur(pcaSonucu, "output/pca_scatter_plot.png");
            gorsellestirmeServisi.screePlotOlustur(pcaSonucu, "output/pca_scree_plot.png");

            // 7. AOP Veri Doğrulama ve Hata Yönetimi Senaryoları
            hataVeDogrulamaSenaryolariniCalistir(veriSetiServisi, pcaAnalizServisi, veriSeti, standartMatris, kovaryansMatrisi);

            // 8. AOP Performans Metrikleri Raporu ve Performans Grafiği
            List<MetodPerformansMetrigi> metrikler = metrikToplayici.tumMetrikleriGetir();
            gorsellestirmeServisi.performansGrafigiOlustur(metrikler, "output/aop_performans_grafigi.png");
            // Performans grafiği üretiminin kendi çağrısını da dahil etmek için güncel raporu bas ve kaydet
            System.out.println();
            System.out.print(metrikToplayici.ozetRaporuOlustur());
            metrikToplayici.raporuDosyayaKaydet("output/performans_raporu.txt");

            if (!noGui) {
                gorsellestirmeServisi.grafikleriPenceredeGoster(pcaSonucu, metrikToplayici.tumMetrikleriGetir());
            }

            System.out.println("Çıktı dosyaları oluşturuldu:");
            System.out.println("  - output/iris_pca_sonuclari.csv");
            System.out.println("  - output/pca_scatter_plot.png");
            System.out.println("  - output/pca_scree_plot.png");
            System.out.println("  - output/aop_performans_grafigi.png");
            System.out.println("  - output/performans_raporu.txt");
            System.out.println("  - logs/pca-aop.log");
            System.out.println("  - logs/pca-errors.log");
        }
    }

    private static void onIslemeOzetiniYazdir(double[][] standartMatris) {
        System.out.println();
        System.out.println("========================================================================================");
        System.out.println("2. ÖN İŞLEME SONUÇLARI (Z-SCORE STANDARDİZASYONU: z = (x - μ) / σ)");
        System.out.println("========================================================================================");
        int n = standartMatris.length;
        int p = standartMatris[0].length;
        for (int j = 0; j < p; j++) {
            double top = 0;
            for (double[] row : standartMatris) top += row[j];
            double ort = top / n;
            double kare = 0;
            for (double[] row : standartMatris) kare += (row[j] - ort) * (row[j] - ort);
            double std = Math.sqrt(kare / (n - 1));
            System.out.printf(Locale.US, "  Özellik #%d -> Yeni Ortalama: %+.6f | Yeni Std. Sapma: %.6f%n",
                    j + 1, ort, std);
        }
        System.out.println("  İlk 3 standartlaştırılmış gözlem:");
        for (int i = 0; i < Math.min(3, n); i++) {
            System.out.printf(Locale.US, "    #%d: [ %+7.4f, %+7.4f, %+7.4f, %+7.4f ]%n",
                    i + 1, standartMatris[i][0], standartMatris[i][1], standartMatris[i][2], standartMatris[i][3]);
        }
    }

    private static void pcaSonuclariniYazdir(PcaSonucu sonuc) {
        System.out.println();
        System.out.println("========================================================================================");
        System.out.println("3. TEMEL BİLEŞENLER ANALİZİ (PCA) SONUÇLARI");
        System.out.println("========================================================================================");

        System.out.println("--- 4x4 Kovaryans (Korelasyon) Matrisi ---");
        double[][] kov = sonuc.getKovaryansMatrisi();
        for (double[] satir : kov) {
            System.out.printf(Locale.US, "  [ %+8.5f  %+8.5f  %+8.5f  %+8.5f ]%n",
                    satir[0], satir[1], satir[2], satir[3]);
        }

        System.out.println();
        System.out.println("--- Özdeğerler (Eigenvalues) ve Açıklanan Varyans Oranları ---");
        System.out.printf(Locale.US, "%-8s | %12s | %18s | %20s%n",
                "Bileşen", "Özdeğer (λ)", "Açıklanan Varyans", "Kümülatif Varyans");
        System.out.println("-------------------------------------------------------------------");
        double[] ozdegerler = sonuc.getOzdegerler();
        double[] oranlar = sonuc.getAciklananVaryansOranlari();
        double[] kumulatif = sonuc.getKumulatifVaryansOranlari();
        for (int i = 0; i < ozdegerler.length; i++) {
            System.out.printf(Locale.US, "PC%-6d | %12.6f | %17.3f%% | %19.3f%%%n",
                    i + 1, ozdegerler[i], oranlar[i] * 100.0, kumulatif[i] * 100.0);
        }

        System.out.println();
        System.out.println("--- Özvektörler (Bileşen Yükleri / Eigenvectors) ---");
        String[] adlar = sonuc.getOzellikAdlari();
        double[][] vec = sonuc.getOzvektorler();
        System.out.printf(Locale.US, "%-22s | %10s | %10s | %10s | %10s%n",
                "Özellik", "PC1", "PC2", "PC3", "PC4");
        System.out.println("-------------------------------------------------------------------------");
        for (int r = 0; r < adlar.length; r++) {
            System.out.printf(Locale.US, "%-22s | %+10.6f | %+10.6f | %+10.6f | %+10.6f%n",
                    adlar[r], vec[r][0], vec[r][1], vec[r][2], vec[r][3]);
        }

        System.out.println();
        System.out.println("--- Dönüştürülmüş Veri İlk 5 Gözlem (4 Boyut -> 2 Boyut: PC1, PC2) ---");
        double[][] donusturulmus = sonuc.getDonusturulmusVeri();
        List<String> turler = sonuc.getTurler();
        for (int i = 0; i < Math.min(5, donusturulmus.length); i++) {
            System.out.printf(Locale.US, "  #%d %-16s -> PC1 = %+8.5f, PC2 = %+8.5f%n",
                    i + 1, "(" + turler.get(i) + ")", donusturulmus[i][0], donusturulmus[i][1]);
        }
    }

    private static void hataVeDogrulamaSenaryolariniCalistir(
            VeriSetiServisi veriSetiServisi,
            PcaAnalizServisi pcaAnalizServisi,
            IrisVeriSeti gecerliVeriSeti,
            double[][] standartMatris,
            double[][] kovaryansMatrisi) {

        System.out.println();
        System.out.println("========================================================================================");
        System.out.println("4. AOP VERİ DOĞRULAMA VE HATA YÖNETİMİ SENARYOLARI");
        System.out.println("========================================================================================");

        // Senaryo 1: Null veri seti
        try {
            veriSetiServisi.veriSetiniIncele(null);
        } catch (RuntimeException e) {
            System.out.println("  [Senaryo 1 Yakalandı] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        // Senaryo 2: Negatif botanik ölçüm değeri
        try {
            IrisVeriSeti hataliVeri = new IrisVeriSeti(List.of(
                    new IrisOrnegi(5.1, -1.5, 1.4, 0.2, "Iris-setosa"),
                    new IrisOrnegi(4.9, 3.0, 1.4, 0.2, "Iris-setosa")
            ));
            veriSetiServisi.onIslemeUygula(hataliVeri);
        } catch (RuntimeException e) {
            System.out.println("  [Senaryo 2 Yakalandı] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        // Senaryo 3: NaN içeren matris
        try {
            double[][] nanMatris = {
                    {0.1, Double.NaN, 0.3, 0.4},
                    {0.2, 0.5, 0.6, 0.7}
            };
            pcaAnalizServisi.kovaryansMatrisiHesapla(nanMatris);
        } catch (RuntimeException e) {
            System.out.println("  [Senaryo 3 Yakalandı] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        // Senaryo 4: Özellik sayısından büyük bileşen sayısı
        try {
            pcaAnalizServisi.pcaUygula(gecerliVeriSeti, standartMatris, kovaryansMatrisi, 6);
        } catch (RuntimeException e) {
            System.out.println("  [Senaryo 4 Yakalandı] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        // Senaryo 5: Olmayan CSV dosyası
        try {
            veriSetiServisi.irisVeriSetiniYukle("olmayan/dizin/iris_yok.csv");
        } catch (RuntimeException e) {
            System.out.println("  [Senaryo 5 Yakalandı] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
