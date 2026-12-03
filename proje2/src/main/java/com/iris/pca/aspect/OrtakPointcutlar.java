package com.iris.pca.aspect;

import org.aspectj.lang.annotation.Pointcut;

/**
 * Uygulama genelindeki AOP kesme noktalarını (pointcut) merkezi olarak tanımlar.
 */
public class OrtakPointcutlar {

    @Pointcut("execution(* com.iris.pca.service..*(..))")
    public void servisKatmani() {
    }

    @Pointcut("@annotation(com.iris.pca.annotation.ZamanOlc)")
    public void zamanOlcMetodlari() {
    }

    @Pointcut("@annotation(com.iris.pca.annotation.Logla) || @within(com.iris.pca.annotation.Logla)")
    public void loglaMetodlari() {
    }

    @Pointcut("@annotation(com.iris.pca.annotation.VeriDogrula)")
    public void veriDogrulaMetodlari() {
    }

    @Pointcut("@annotation(com.iris.pca.annotation.PerformansIzle)")
    public void performansIzleMetodlari() {
    }
}
