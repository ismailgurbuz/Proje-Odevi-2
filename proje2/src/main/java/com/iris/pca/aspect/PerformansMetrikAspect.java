package com.iris.pca.aspect;

import com.iris.pca.metrics.PerformansMetrikToplayici;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * @PerformansIzle anotasyonlu metodların çalışma süresini, bellek kullanım değişimini
 * ve başarı/hata istatistiklerini toplayarak PerformansMetrikToplayici'ye aktarır.
 */
@Aspect
@Component
@Order(3)
public class PerformansMetrikAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformansMetrikAspect.class);
    private final PerformansMetrikToplayici toplayici;

    public PerformansMetrikAspect(PerformansMetrikToplayici toplayici) {
        this.toplayici = toplayici;
    }

    @Around("com.iris.pca.aspect.OrtakPointcutlar.performansIzleMetodlari()")
    public Object performansTopla(ProceedingJoinPoint joinPoint) throws Throwable {
        String metodAdi = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();
        Runtime runtime = Runtime.getRuntime();
        long baslangicBellek = runtime.totalMemory() - runtime.freeMemory();
        long baslangicNs = System.nanoTime();

        boolean basarili = false;
        String hataMesaji = null;
        try {
            Object sonuc = joinPoint.proceed();
            basarili = true;
            return sonuc;
        } catch (Throwable t) {
            hataMesaji = t.getClass().getSimpleName() + ": " + t.getMessage();
            throw t;
        } finally {
            long bitisNs = System.nanoTime();
            long bitisBellek = runtime.totalMemory() - runtime.freeMemory();
            long sureNs = bitisNs - baslangicNs;
            long bellekDegisimi = bitisBellek - baslangicBellek;

            toplayici.kaydet(metodAdi, sureNs, bellekDegisimi, basarili, hataMesaji);

            log.debug(String.format(Locale.US,
                    "[PERFORMANS] %s | Durum=%s | Süre=%.3f ms | BellekΔ=%.2f KB",
                    metodAdi,
                    basarili ? "BAŞARILI" : "HATALI",
                    sureNs / 1_000_000.0,
                    bellekDegisimi / 1024.0));
        }
    }
}
