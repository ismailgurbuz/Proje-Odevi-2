package com.iris.pca.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * İşaretlenen metodun çalışma süresinin AOP ile nanosaniye hassasiyetinde
 * ölçülmesini ve eşik değer kontrolünün yapılmasını sağlar.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ZamanOlc {
    long esikMs() default 500L;
}
