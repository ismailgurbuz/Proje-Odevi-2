package com.iris.pca.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Metod çalışmadan önce parametrelerin AOP tarafından doğrulama kurallarına
 * göre denetlenmesini sağlar.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface VeriDogrula {
}
