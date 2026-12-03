package com.iris.pca.service;

import com.iris.pca.annotation.Logla;
import com.iris.pca.annotation.PerformansIzle;
import com.iris.pca.annotation.VeriDogrula;
import com.iris.pca.annotation.ZamanOlc;
import com.iris.pca.model.IrisVeriSeti;
import com.iris.pca.model.PcaSonucu;

/**
 * Kovaryans matrisi hesaplama, PCA boyut indirgeme ve sonuç dışa aktarma işlemlerini
 * tanımlayan servis arayüzü.
 */
public interface PcaAnalizServisi {

    @Logla(aciklama = "Standartlaştırılmış veri üzerinden kovaryans matrisi hesaplanması")
    @ZamanOlc(esikMs = 200)
    @VeriDogrula
    @PerformansIzle
    double[][] kovaryansMatrisiHesapla(double[][] standartMatris);

    @Logla(aciklama = "Özdeğer/özvektör ayrıştırması ve PCA projeksiyonu")
    @ZamanOlc(esikMs = 300)
    @VeriDogrula
    @PerformansIzle
    PcaSonucu pcaUygula(IrisVeriSeti veriSeti, double[][] standartMatris, double[][] kovaryansMatrisi, int bilesenSayisi);

    @Logla(aciklama = "PCA projeksiyon sonuçlarının CSV dosyasına kaydedilmesi")
    @ZamanOlc(esikMs = 300)
    @PerformansIzle
    void sonuclariCsvOlarakKaydet(PcaSonucu sonuc, String dosyaYolu);
}
