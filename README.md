# Iris Veri Seti Üzerinde PCA ve AOP Uygulaması

Bu proje, makine öğrenmesinde sıklıkla kullanılan **Iris** veri seti üzerinde **Temel Bileşenler Analizi (PCA)** uygulayarak boyut indirgeme gerçekleştiren ve tüm işlem sürecini **Aspect Oriented Programming (AOP)** yaklaşımıyla izleyen, doğrulayan, loglayan ve performans metriklerini toplayan Java/Maven uygulamasıdır.

## Kullanılan Teknolojiler ve 3. Parti Kütüphaneler

- **Java 21** (Maven Compiler Release 21, OpenJDK 27 uyumlu)
- **Spring Context & Spring AOP 6.2.5** (`@EnableAspectJAutoProxy(proxyTargetClass = false)` ile JDK Dynamic Proxy)
- **AspectJ Weaver 1.9.22.1** (`@Aspect`, `@Pointcut`, `@Before`, `@After`, `@AfterReturning`, `@AfterThrowing`, `@Around`)
- **Apache Commons Math3 3.6.1** (`Array2DRowRealMatrix`, `EigenDecomposition` ile kovaryans ve özdeğer/özvektör ayrıştırması)
- **JFreeChart 1.5.5** (PCA Scatter Plot, Scree Plot ve AOP Performans Grafiği üretimi + Swing önizleme)
- **Logback Classic 1.5.16 & SLF4J** (Konsol, `logs/pca-aop.log` ve `logs/pca-errors.log` log yönetimi)
- **JUnit 5.11.4** (Birim ve AOP entegrasyon testleri)

## Proje Yapısı

- `src/main/resources/data/iris.csv`: Resmi UCI Iris veri seti (150 örnek, 4 özellik, 3 sınıf)
- `src/main/resources/logback.xml`: Konsol, genel log ve hata logu yapılandırması
- `src/main/java/com/iris/pca/annotation/`: `@Logla`, `@ZamanOlc`, `@VeriDogrula`, `@PerformansIzle`
- `src/main/java/com/iris/pca/aspect/`: `OrtakPointcutlar`, `LoglamaAspect`, `HataYonetimiAspect`, `PerformansMetrikAspect`, `ZamanlamaAspect`, `VeriDogrulamaAspect`
- `src/main/java/com/iris/pca/exception/`: `VeriYuklemeHatasi`, `VeriDogrulamaHatasi`, `PcaHesaplamaHatasi`
- `src/main/java/com/iris/pca/metrics/`: `PerformansMetrikToplayici`
- `src/main/java/com/iris/pca/model/`: `IrisOrnegi`, `IrisVeriSeti`, `OzellikIstatistigi`, `PcaSonucu`, `MetodPerformansMetrigi`
- `src/main/java/com/iris/pca/service/`: `VeriSetiServisi`, `PcaAnalizServisi`, `GorsellestirmeServisi` ve `impl/` implementasyonları
- `src/main/java/com/iris/pca/Main.java`: Uçtan uca PCA + AOP + kontrollü hata senaryoları akışı
- `src/test/java/com/iris/pca/PcaVeAopTest.java`: 6 adet JUnit 5 doğrulama testi
- `rapor_metni.pdf`: A4 formatında kapsamlı ödev raporu (elle A4 kağıdına yazım için hazır)
- `video_metni.pdf`: 4–10 dakika aralığına uygun zaman damgalı video anlatım metni

## Çalıştırma Komutları

### Testleri Çalıştırma
```bash
mvn test
```

### Uygulamayı Çalıştırma (Grafik Penceresi ile - Video Çekimi İçin)
```bash
mvn exec:java
```

### Uygulamayı Headless (Sadece PNG/CSV/Log Çıktıları ile) Çalıştırma
```bash
mvn exec:java "-Dexec.args=--no-gui"
```

## Üretilen Çıktılar

- `output/iris_pca_sonuclari.csv`: 150 gözlemin PC1 ve PC2 koordinatları
- `output/pca_scatter_plot.png`: PC1 vs PC2 2B dağılım grafiği
- `output/pca_scree_plot.png`: Bireysel ve kümülatif açıklanan varyans grafiği
- `output/aop_performans_grafigi.png`: Servis metodlarının çalışma süreleri grafiği
- `output/performans_raporu.txt`: AOP performans metrikleri özet tablosu
- `logs/pca-aop.log`: Tüm işlem adımlarının logları
- `logs/pca-errors.log`: Yakalanan hata kayıtları

