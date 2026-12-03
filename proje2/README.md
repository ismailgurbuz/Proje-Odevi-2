# Iris Veri Seti Üzerinde PCA ve Spring AOP Uygulaması

Bu proje, makine öğrenmesinde klasik olarak kullanılan **Iris** veri seti üzerinde **Temel Bileşenler Analizi (PCA — Principal Component Analysis)** uygulayarak 4 boyutlu veriyi 2 boyuta (`PC1`, `PC2`) indirgeyen ve tüm servis katmanı işlemlerini **Aspect Oriented Programming (AOP)** yaklaşımıyla izleyen, doğrulayan, loglayan, hata yönetimini merkezileştiren ve performans metriklerini toplayan bir Java / Maven uygulamasıdır.

---

## Özellikler

- **Veri Yükleme ve İnceleme:** Resmi UCI Iris veri setini (`150` örnek, `4` özellik, `3` tür) okur; tür dağılımını ve özellik bazlı özet istatistikleri (ortalama, standart sapma, min, maks) hesaplar.
- **Ön İşleme (Z-Score Standardizasyonu):** Tüm sayısal özellikleri `z = (x - μ) / σ` formülü ile ortalama `0`, standart sapma `1` olacak şekilde standartlaştırır.
- **Temel Bileşenler Analizi (PCA):**
  - `4x4` kovaryans (korelasyon) matrisi hesaplama
  - `EigenDecomposition` ile özdeğer ve özvektör ayrıştırması
  - Açıklanan varyans ve kümülatif varyans oranlarının hesaplanması
  - Verinin seçilen bileşen sayısına (`k = 2`) dönüştürülmesi
- **Spring AOP ile Kesişen İlgiler (Cross-Cutting Concerns):**
  - Özel anotasyonlar (`@Logla`, `@VeriDogrula`, `@PerformansIzle`, `@ZamanOlc`)
  - JDK Dynamic Proxy (`@EnableAspectJAutoProxy(proxyTargetClass = false)`) üzerinden otomatik aspect yürütme
  - Sıralı (`@Order(1)`–`@Order(5)`) 5 ayrı aspect ile loglama, merkezi hata yönetimi, metrik toplama, süre ölçümü ve girdi doğrulama
- **Görselleştirme ve Raporlama:**
  - `PC1` vs `PC2` 2B dağılım grafiği (Scatter Plot)
  - Açıklanan ve kümülatif varyans grafiği (Scree Plot)
  - Servis metodlarının çalışma sürelerini gösteren AOP performans grafiği
  - İsteğe bağlı Swing penceresinde grafik önizlemesi (`--no-gui` ile kapatılabilir)
  - CSV sonuç dosyası, metin performans raporu ve Logback dosya logları

---

## Kullanılan Teknolojiler ve Kütüphaneler

| Teknoloji / Kütüphane | Sürüm | Kullanım Amacı |
| --- | --- | --- |
| **Java** | 21 | Uygulama dili (`maven.compiler.release=21`) |
| **Spring Context & Spring AOP** | 6.2.5 | IoC konteyneri ve JDK Dynamic Proxy tabanlı AOP altyapısı |
| **AspectJ Weaver** | 1.9.22.1 | `@Aspect`, `@Pointcut`, `@Before`, `@After`, `@AfterReturning`, `@AfterThrowing`, `@Around` |
| **Apache Commons Math3** | 3.6.1 | `Array2DRowRealMatrix` ve `EigenDecomposition` ile kovaryans/PCA hesaplamaları |
| **JFreeChart** | 1.5.5 | Scatter Plot, Scree Plot ve AOP Performans grafiklerinin PNG ve Swing UI üretimi |
| **Logback Classic & SLF4J** | 1.5.16 | Konsol, `logs/pca-aop.log` ve `logs/pca-errors.log` log yönetimi |
| **JUnit 5 (`junit-jupiter`)** | 5.11.4 | Birim ve AOP entegrasyon testleri |

---

## Proje Yapısı

```text
.
├── pom.xml
├── README.md
├── logs/                                  # Çalışma zamanında üretilen log dosyaları
│   ├── pca-aop.log
│   └── pca-errors.log
├── output/                                # Çalışma zamanında üretilen CSV, PNG ve rapor çıktıları
│   ├── iris_pca_sonuclari.csv
│   ├── pca_scatter_plot.png
│   ├── pca_scree_plot.png
│   ├── aop_performans_grafigi.png
│   └── performans_raporu.txt
└── src/
    ├── main/
    │   ├── java/com/iris/pca/
    │   │   ├── Main.java                  # Uçtan uca PCA + AOP akışı ve hata senaryoları
    │   │   ├── config/
    │   │   │   └── UygulamaKonfigurasyonu.java
    │   │   ├── annotation/                # Özel AOP anotasyonları
    │   │   │   ├── Logla.java
    │   │   │   ├── PerformansIzle.java
    │   │   │   ├── VeriDogrula.java
    │   │   │   └── ZamanOlc.java
    │   │   ├── aspect/                    # AOP kesme noktaları ve aspect sınıfları
    │   │   │   ├── OrtakPointcutlar.java
    │   │   │   ├── LoglamaAspect.java
    │   │   │   ├── HataYonetimiAspect.java
    │   │   │   ├── PerformansMetrikAspect.java
    │   │   │   ├── ZamanlamaAspect.java
    │   │   │   └── VeriDogrulamaAspect.java
    │   │   ├── exception/                 # Özel çalışma zamanı istisnaları
    │   │   │   ├── VeriYuklemeHatasi.java
    │   │   │   ├── VeriDogrulamaHatasi.java
    │   │   │   └── PcaHesaplamaHatasi.java
    │   │   ├── metrics/
    │   │   │   └── PerformansMetrikToplayici.java
    │   │   ├── model/
    │   │   │   ├── IrisOrnegi.java
    │   │   │   ├── IrisVeriSeti.java
    │   │   │   ├── OzellikIstatistigi.java
    │   │   │   ├── PcaSonucu.java
    │   │   │   └── MetodPerformansMetrigi.java
    │   │   └── service/
    │   │       ├── VeriSetiServisi.java
    │   │       ├── PcaAnalizServisi.java
    │   │       ├── GorsellestirmeServisi.java
    │   │       └── impl/
    │   │           ├── VeriSetiServisiImpl.java
    │   │           ├── PcaAnalizServisiImpl.java
    │   │           └── GorsellestirmeServisiImpl.java
    │   └── resources/
    │       ├── logback.xml                # Konsol, tüm loglar ve hata logu yapılandırması
    │       └── data/iris.csv              # UCI Iris veri seti (150 satır, 4 özellik, 3 sınıf)
    └── test/
        └── java/com/iris/pca/
            └── PcaVeAopTest.java          # 6 adet JUnit 5 doğrulama testi
```

---

## AOP Mimarisi

Servis katmanı arayüz tabanlıdır ve `UygulamaKonfigurasyonu` üzerinden JDK Dynamic Proxy etkinleştirilmiştir. Kesme noktaları `OrtakPointcutlar` sınıfında toplanır ve aspect'ler aşağıdaki öncelik sırasıyla çalışır:

1. **`LoglamaAspect` (`@Order(1)`)** — `@Logla` için `@Before`, `@AfterReturning` ve `@After` advice'ları ile metod giriş/çıkış ve dönüş bilgilerini loglar.
2. **`HataYonetimiAspect` (`@Order(2)`)** — Servis katmanındaki (`com.iris.pca.service..*`) tüm fırlatılan istisnaları `@AfterThrowing` ile yakalayıp hata loguna kaydeder.
3. **`PerformansMetrikAspect` (`@Order(3)`)** — `@PerformansIzle` metodlarını `@Around` ile sararak çağrı, başarı/hata sayıları ve nanosaniye bazlı süre istatistiklerini `PerformansMetrikToplayici` içinde biriktirir.
4. **`ZamanlamaAspect` (`@Order(4)`)** — `@ZamanOlc` metodlarının çalışma süresini `@Around` ile ölçer ve loglar.
5. **`VeriDogrulamaAspect` (`@Order(5)`)** — `@VeriDogrula` metodlarında girdi parametrelerini (`null` kontrolü, negatif ölçüm değeri, `NaN` matris elemanları, geçersiz bileşen sayısı vb.) `@Before` ile doğrular ve ihlalde `VeriDogrulamaHatasi` fırlatır.

### Kontrollü Hata ve Doğrulama Senaryoları

`Main.java` içerisinde AOP doğrulama ve hata yakalama akışını göstermek amacıyla 5 kontrollü senaryo çalıştırılır:

1. `null` veri seti ile `veriSetiniIncele(null)` çağrısı
2. Negatif botanik ölçüm değeri içeren veri seti ile `onIslemeUygula(...)` çağrısı
3. `Double.NaN` içeren matris ile `kovaryansMatrisiHesapla(...)` çağrısı
4. Özellik sayısından (`4`) büyük bileşen sayısı (`6`) ile `pcaUygula(...)` çağrısı
5. Var olmayan dosya yolu ile `irisVeriSetiniYukle(...)` çağrısı

---

## Kurulum ve Çalıştırma

### Gereksinimler

- **JDK 21** (veya uyumlu daha güncel JDK)
- **Apache Maven 3.8+**

### Testleri Çalıştırma

`PcaVeAopTest` sınıfındaki 6 JUnit 5 testini (veri yükleme/istatistik, Z-Score ön işleme, kovaryans ve PCA matematiksel doğruluğu, Spring AOP proxy ve doğrulama kontrolleri, performans metrik sayacı, CSV/PNG çıktı üretimi) çalıştırır:

```bash
mvn test
```

### Uygulamayı Çalıştırma (Grafik Penceresi ile)

PCA analizini çalıştırır, çıktıları üretir ve JFreeChart grafiklerini Swing penceresinde gösterir:

```bash
mvn exec:java
```

### Uygulamayı Headless Modda Çalıştırma (GUI Olmadan)

Swing penceresi açmadan yalnızca konsol çıktısı, CSV, PNG grafikleri, performans raporu ve log dosyalarını üretir:

```bash
mvn exec:java "-Dexec.args=--no-gui"
```

---

## Üretilen Çıktılar

Uygulama çalıştırıldığında aşağıdaki dosyalar oluşturulur / güncellenir:

- **`output/iris_pca_sonuclari.csv`**: 150 gözlemin `PC1`, `PC2` koordinatları ve tür bilgisi
- **`output/pca_scatter_plot.png`**: Türlere göre renklendirilmiş `PC1` vs `PC2` 2B dağılım grafiği
- **`output/pca_scree_plot.png`**: Bileşen bazlı bireysel ve kümülatif açıklanan varyans grafiği
- **`output/aop_performans_grafigi.png`**: AOP tarafından ölçülen servis metodlarının çalışma süreleri grafiği
- **`output/performans_raporu.txt`**: Metod bazlı çağrı, başarı/hata ve min/ort/maks süre özet tablosu
- **`logs/pca-aop.log`**: `DEBUG` ve üzeri tüm uygulama ve AOP işlem logları
- **`logs/pca-errors.log`**: Yalnızca `ERROR` seviyesindeki yakalanan hata kayıtları
