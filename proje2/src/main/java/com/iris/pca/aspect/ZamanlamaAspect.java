package com.iris.pca.aspect;

import com.iris.pca.annotation.ZamanOlc;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * @ZamanOlc anotasyonlu metodların çalışma süresini nanosaniye hassasiyetinde ölçer
 * ve belirlenen eşik değeri aşıldığında uyarı üretir.
 */
@Aspect
@Component
@Order(4)
public class ZamanlamaAspect {

    private static final Logger log = LoggerFactory.getLogger(ZamanlamaAspect.class);

    @Around("com.iris.pca.aspect.OrtakPointcutlar.zamanOlcMetodlari()")
    public Object sureOlc(ProceedingJoinPoint joinPoint) throws Throwable {
        long esikMs = esikDegeriBul(joinPoint);
        String metodAdi = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName() + "()";

        long baslangic = System.nanoTime();
        boolean basarili = false;
        try {
            Object sonuc = joinPoint.proceed();
            basarili = true;
            return sonuc;
        } finally {
            long gecenNs = System.nanoTime() - baslangic;
            double gecenMs = gecenNs / 1_000_000.0;
            double gecenUs = gecenNs / 1_000.0;

            if (gecenMs > esikMs) {
                log.warn(String.format(Locale.US,
                        "[ZAMANLAMA-UYARI] %s eşik değeri (%d ms) aşıldı! Süre: %.3f ms (%.1f µs) | Durum=%s",
                        metodAdi, esikMs, gecenMs, gecenUs, basarili ? "BAŞARILI" : "HATALI"));
            } else {
                log.info(String.format(Locale.US,
                        "[ZAMANLAMA] %s tamamlandı | Süre: %.3f ms (%.1f µs) | Eşik: %d ms | Durum=%s",
                        metodAdi, gecenMs, gecenUs, esikMs, basarili ? "BAŞARILI" : "HATALI"));
            }
        }
    }

    private long esikDegeriBul(ProceedingJoinPoint joinPoint) {
        if (joinPoint.getSignature() instanceof MethodSignature ms) {
            Method interfaceMethod = ms.getMethod();
            ZamanOlc ann = interfaceMethod.getAnnotation(ZamanOlc.class);
            if (ann == null && joinPoint.getTarget() != null) {
                Method targetMethod = AopUtils.getMostSpecificMethod(interfaceMethod, joinPoint.getTarget().getClass());
                ann = targetMethod.getAnnotation(ZamanOlc.class);
            }
            if (ann != null) {
                return ann.esikMs();
            }
        }
        return 500L;
    }
}
