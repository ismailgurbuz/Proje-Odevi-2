package com.iris.pca.service;

import com.iris.pca.annotation.Logla;
import com.iris.pca.annotation.PerformansIzle;
import com.iris.pca.annotation.VeriDogrula;
import com.iris.pca.annotation.ZamanOlc;
import com.iris.pca.model.IrisVeriSeti;

/**
 * Iris veri setinin yüklenmesi, kapsamının incelenmesi ve ön işleme (Z-Score)
 * adımlarını tanımlayan servis arayüzü.
 */
public interface VeriSetiServisi {

    @Logla(aciklama = "Iris CSV veri setinin yüklenmesi")
    @ZamanOlc(esikMs = 300)
    @VeriDogrula
    @PerformansIzle
    IrisVeriSeti irisVeriSetiniYukle(String kaynakYolu);

    @Logla(aciklama = "Veri setinin kapsamı ve tanımlayıcı istatistiklerin incelenmesi")
    @ZamanOlc(esikMs = 300)
    @VeriDogrula
    @PerformansIzle
    void veriSetiniIncele(IrisVeriSeti veriSeti);

    @Logla(aciklama = "Z-Score standardizasyonu ile veri ön işleme")
    @ZamanOlc(esikMs = 200)
    @VeriDogrula
    @PerformansIzle
    double[][] onIslemeUygula(IrisVeriSeti veriSeti);
}
