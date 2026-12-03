package com.iris.pca.aspect;

import com.iris.pca.annotation.Logla;
import com.iris.pca.model.IrisVeriSeti;
import com.iris.pca.model.PcaSonucu;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Locale;

/**
 * @Logla anotasyonu ile işaretlenen servis adımlarının giriş, dönüş ve tamamlanma
 * durumlarını yapılandırılmış biçimde loglar.
 */
@Aspect
@Component
@Order(1)
public class LoglamaAspect {

    private static final Logger log = LoggerFactory.getLogger(LoglamaAspect.class);

    @Before("com.iris.pca.aspect.OrtakPointcutlar.loglaMetodlari()")
    public void metodGirisLogla(JoinPoint joinPoint) {
        String metodAdi = kisaMetodAdi(joinPoint);
        String aciklama = aciklamaBul(joinPoint);
        String argumanOzeti = argumanlariOzetle(joinPoint.getArgs());
        if (aciklama.isEmpty()) {
            log.info("[LOG-GİRİŞ] {} çağrılıyor | Argümanlar: {}", metodAdi, argumanOzeti);
        } else {
            log.info("[LOG-GİRİŞ] {} ({}) çağrılıyor | Argümanlar: {}", metodAdi, aciklama, argumanOzeti);
        }
    }

    @AfterReturning(pointcut = "com.iris.pca.aspect.OrtakPointcutlar.loglaMetodlari()", returning = "sonuc")
    public void metodCikisLogla(JoinPoint joinPoint, Object sonuc) {
        String metodAdi = kisaMetodAdi(joinPoint);
        log.info("[LOG-ÇIKIŞ] {} başarıyla tamamlandı | Dönüş: {}", metodAdi, degerOzetle(sonuc));
    }

    @After("com.iris.pca.aspect.OrtakPointcutlar.loglaMetodlari()")
    public void metodTamamlandiLogla(JoinPoint joinPoint) {
        log.debug("[LOG-SON] {} işlem adımı sonlandı.", kisaMetodAdi(joinPoint));
    }

    private String kisaMetodAdi(JoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName() + "()";
    }

    private String aciklamaBul(JoinPoint joinPoint) {
        if (!(joinPoint.getSignature() instanceof MethodSignature ms)) {
            return "";
        }
        Method interfaceMethod = ms.getMethod();
        Logla ann = interfaceMethod.getAnnotation(Logla.class);
        if (ann == null && joinPoint.getTarget() != null) {
            Method targetMethod = AopUtils.getMostSpecificMethod(interfaceMethod, joinPoint.getTarget().getClass());
            ann = targetMethod.getAnnotation(Logla.class);
            if (ann == null) {
                ann = joinPoint.getTarget().getClass().getAnnotation(Logla.class);
            }
        }
        return ann != null ? ann.aciklama() : "";
    }

    public static String argumanlariOzetle(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(degerOzetle(args[i]));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String degerOzetle(Object deger) {
        if (deger == null) {
            return "null";
        }
        if (deger instanceof IrisVeriSeti veriSeti) {
            return String.format("IrisVeriSeti(%d örnek, %d özellik)",
                    veriSeti.ornekSayisi(), veriSeti.ozellikSayisi());
        }
        if (deger instanceof PcaSonucu pca) {
            return String.format(Locale.US, "PcaSonucu(bileşen=%d, PC1=%.2f%%, PC2=%.2f%%)",
                    pca.getBilesenSayisi(),
                    pca.getAciklananVaryansOranlari()[0] * 100.0,
                    pca.getAciklananVaryansOranlari().length > 1 ? pca.getAciklananVaryansOranlari()[1] * 100.0 : 0.0);
        }
        if (deger instanceof double[][] matris) {
            int sutun = matris.length > 0 && matris[0] != null ? matris[0].length : 0;
            return String.format("double[%d][%d]", matris.length, sutun);
        }
        if (deger instanceof Collection<?> koleksiyon) {
            return koleksiyon.getClass().getSimpleName() + "(size=" + koleksiyon.size() + ")";
        }
        if (deger instanceof String metin) {
            return "\"" + metin + "\"";
        }
        return deger.toString();
    }
}
