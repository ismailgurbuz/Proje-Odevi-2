package com.iris.pca.aspect;

import com.iris.pca.exception.PcaHesaplamaHatasi;
import com.iris.pca.exception.VeriDogrulamaHatasi;
import com.iris.pca.exception.VeriYuklemeHatasi;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Servis katmanında oluşan tüm istisnaları yakalayıp sınıflandırır ve
 * ayrıntılı hata logu üretir (logs/pca-errors.log dosyasına da yazılır).
 */
@Aspect
@Component
@Order(2)
public class HataYonetimiAspect {

    private static final Logger log = LoggerFactory.getLogger(HataYonetimiAspect.class);

    @AfterThrowing(pointcut = "com.iris.pca.aspect.OrtakPointcutlar.servisKatmani()", throwing = "hata")
    public void hataYakalaVeLogla(JoinPoint joinPoint, Throwable hata) {
        String metodAdi = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName() + "()";
        String kategori = hataKategorisiBelirle(hata);
        String argumanOzeti = LoglamaAspect.argumanlariOzetle(joinPoint.getArgs());
        String kokNeden = hata.getCause() != null ? hata.getCause().toString() : "Yok";

        log.error("[HATA-YÖNETİMİ] Kategori={} | Metod={} | HataTürü={} | Mesaj={} | KökNeden={} | Argümanlar={}",
                kategori,
                metodAdi,
                hata.getClass().getSimpleName(),
                hata.getMessage(),
                kokNeden,
                argumanOzeti);
    }

    private String hataKategorisiBelirle(Throwable hata) {
        if (hata instanceof VeriDogrulamaHatasi) {
            return "VERİ_DOĞRULAMA_HATASI";
        }
        if (hata instanceof VeriYuklemeHatasi) {
            return "VERİ_YÜKLEME_HATASI";
        }
        if (hata instanceof PcaHesaplamaHatasi) {
            return "PCA_HESAPLAMA_HATASI";
        }
        return "BEKLENMEYEN_SİSTEM_HATASI";
    }
}
