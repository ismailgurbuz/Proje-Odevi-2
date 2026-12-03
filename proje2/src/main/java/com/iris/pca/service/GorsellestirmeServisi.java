package com.iris.pca.service;

import com.iris.pca.annotation.Logla;
import com.iris.pca.annotation.PerformansIzle;
import com.iris.pca.annotation.ZamanOlc;
import com.iris.pca.model.MetodPerformansMetrigi;
import com.iris.pca.model.PcaSonucu;

import java.util.List;

/**
 * PCA sonuçlarını ve AOP performans metriklerini görselleştiren servis arayüzü.
 */
public interface GorsellestirmeServisi {

    @Logla(aciklama = "PC1-PC2 dağılım grafiğinin (Scatter Plot) PNG olarak üretilmesi")
    @ZamanOlc(esikMs = 1500)
    @PerformansIzle
    void pcaDagilimGrafigiOlustur(PcaSonucu sonuc, String dosyaYolu);

    @Logla(aciklama = "Açıklanan varyans Scree Plot grafiğinin PNG olarak üretilmesi")
    @ZamanOlc(esikMs = 1500)
    @PerformansIzle
    void screePlotOlustur(PcaSonucu sonuc, String dosyaYolu);

    @Logla(aciklama = "AOP metod performans metrikleri grafiğinin PNG olarak üretilmesi")
    @ZamanOlc(esikMs = 1500)
    @PerformansIzle
    void performansGrafigiOlustur(List<MetodPerformansMetrigi> metrikler, String dosyaYolu);

    @Logla(aciklama = "Grafiklerin Swing penceresinde görüntülenmesi")
    @ZamanOlc(esikMs = 2000)
    @PerformansIzle
    void grafikleriPenceredeGoster(PcaSonucu sonuc, List<MetodPerformansMetrigi> metrikler);
}
