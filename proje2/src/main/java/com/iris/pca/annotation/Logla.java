package com.iris.pca.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * İşaretlenen metod veya sınıfın giriş, çıkış ve tamamlanma adımlarının
 * AOP ile yapılandırılmış biçimde loglanmasını sağlar.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface Logla {
    String aciklama() default "";
}
