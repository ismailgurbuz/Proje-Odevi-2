package com.iris.pca.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Spring IoC ve AOP konfigürasyonu.
 * Servis katmanı arayüz tabanlı olduğundan JDK Dynamic Proxy (proxyTargetClass = false)
 * kullanılır; bu sayede modern JDK sürümlerinde bytecode uyumluluk riski olmadan çalışır.
 */
@Configuration
@ComponentScan(basePackages = "com.iris.pca")
@EnableAspectJAutoProxy(proxyTargetClass = false)
public class UygulamaKonfigurasyonu {
}
