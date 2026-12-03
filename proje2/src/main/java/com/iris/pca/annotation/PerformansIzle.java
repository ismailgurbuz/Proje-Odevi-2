package com.iris.pca.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Metod çağrısı sayacı, süre dağılımı ve bellek değişimi gibi performans
 * metriklerinin AOP ile merkezi toplayıcıya kaydedilmesini sağlar.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface PerformansIzle {
}
