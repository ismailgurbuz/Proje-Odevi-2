package com.iris.pca.aspect;

import com.iris.pca.exception.VeriDogrulamaHatasi;
import com.iris.pca.model.IrisOrnegi;
import com.iris.pca.model.IrisVeriSeti;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * @VeriDogrula anotasyonu ile işaretlenen metodlar çalışmadan önce
 * tüm giriş verilerini doğrular; ihlal durumunda VeriDogrulamaHatasi fırlatır.
 */
@Aspect
@Component
@Order(5)
public class VeriDogrulamaAspect {

    private static final Logger log = LoggerFactory.getLogger(VeriDogrulamaAspect.class);

    @Before("com.iris.pca.aspect.OrtakPointcutlar.veriDogrulaMetodlari()")
    public void parametreleriDogrula(JoinPoint joinPoint) {
        String metodAdi = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName() + "()";
        Object[] args = joinPoint.getArgs();

        int bilinenOzellikSayisi = -1;
        for (Object arg : args) {
            if (arg instanceof IrisVeriSeti veriSeti) {
                irisVeriSetiniDogrula(veriSeti);
                bilinenOzellikSayisi = veriSeti.ozellikSayisi();
            } else if (arg instanceof double[][] matris) {
                matrisiDogrula(matris);
                if (bilinenOzellikSayisi < 0 && matris.length > 0) {
                    bilinenOzellikSayisi = matris[0].length;
                }
            } else if (arg instanceof String metin) {
                if (metin.isBlank()) {
                    throw new VeriDogrulamaHatasi(metodAdi + " için dosya/kaynak yolu boş olamaz.");
                }
            } else if (arg == null) {
                throw new VeriDogrulamaHatasi(metodAdi + " metoduna null argüman gönderilemez.");
            }
        }

        for (Object arg : args) {
            if (arg instanceof Integer bilesenSayisi) {
                if (bilesenSayisi < 1) {
                    throw new VeriDogrulamaHatasi("PCA bileşen sayısı en az 1 olmalıdır. Verilen: " + bilesenSayisi);
                }
                if (bilinenOzellikSayisi > 0 && bilesenSayisi > bilinenOzellikSayisi) {
                    throw new VeriDogrulamaHatasi(String.format(
                            "PCA bileşen sayısı (%d), özellik sayısından (%d) büyük olamaz.",
                            bilesenSayisi, bilinenOzellikSayisi));
                }
            }
        }

        log.info("[DOĞRULAMA] {} giriş parametreleri tüm kurallardan başarıyla geçti.", metodAdi);
    }

    private void irisVeriSetiniDogrula(IrisVeriSeti veriSeti) {
        if (veriSeti == null) {
            throw new VeriDogrulamaHatasi("Iris veri seti null olamaz.");
        }
        if (veriSeti.getOrnekler().isEmpty()) {
            throw new VeriDogrulamaHatasi("Iris veri seti boş olamaz.");
        }
        if (veriSeti.ornekSayisi() < 2) {
            throw new VeriDogrulamaHatasi("PCA analizi için en az 2 örnek gereklidir. Mevcut: " + veriSeti.ornekSayisi());
        }
        for (int i = 0; i < veriSeti.ornekSayisi(); i++) {
            IrisOrnegi o = veriSeti.getOrnekler().get(i);
            if (o == null) {
                throw new VeriDogrulamaHatasi("Veri setindeki " + (i + 1) + ". örnek null.");
            }
            if (o.getTur() == null || o.getTur().isBlank()) {
                throw new VeriDogrulamaHatasi((i + 1) + ". örnekte tür etiketi boş.");
            }
            double[] ozellikler = o.ozellikDizisi();
            for (int j = 0; j < ozellikler.length; j++) {
                double val = ozellikler[j];
                if (!Double.isFinite(val)) {
                    throw new VeriDogrulamaHatasi(String.format(
                            "%d. örnekte geçersiz sayısal değer (NaN/Infinite) tespit edildi.", i + 1));
                }
                if (val <= 0.0) {
                    throw new VeriDogrulamaHatasi(String.format(
                            "%d. örnekte pozitif olmayan botanik ölçüm değeri (%.4f) tespit edildi.", i + 1, val));
                }
            }
        }
    }

    private void matrisiDogrula(double[][] matris) {
        if (matris == null || matris.length == 0) {
            throw new VeriDogrulamaHatasi("Matris null veya boş olamaz.");
        }
        if (matris[0] == null || matris[0].length == 0) {
            throw new VeriDogrulamaHatasi("Matrisin ilk satırı null veya boş olamaz.");
        }
        int beklenenSutun = matris[0].length;
        for (int i = 0; i < matris.length; i++) {
            if (matris[i] == null || matris[i].length != beklenenSutun) {
                throw new VeriDogrulamaHatasi(String.format(
                        "Matris dikdörtgen yapıda değil: %d. satır beklenen %d sütun yerine farklı uzunlukta.",
                        i, beklenenSutun));
            }
            for (int j = 0; j < beklenenSutun; j++) {
                if (!Double.isFinite(matris[i][j])) {
                    throw new VeriDogrulamaHatasi(String.format(
                            "Matris[%d][%d] konumunda NaN veya Infinite değer tespit edildi.", i, j));
                }
            }
        }
    }
}
