package com.iris.pca;

import com.iris.pca.config.UygulamaKonfigurasyonu;
import com.iris.pca.exception.VeriDogrulamaHatasi;
import com.iris.pca.exception.VeriYuklemeHatasi;
import com.iris.pca.metrics.PerformansMetrikToplayici;
import com.iris.pca.model.IrisOrnegi;
import com.iris.pca.model.IrisVeriSeti;
import com.iris.pca.model.MetodPerformansMetrigi;
import com.iris.pca.model.OzellikIstatistigi;
import com.iris.pca.model.PcaSonucu;
import com.iris.pca.service.GorsellestirmeServisi;
import com.iris.pca.service.PcaAnalizServisi;
import com.iris.pca.service.VeriSetiServisi;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PcaVeAopTest {

    private AnnotationConfigApplicationContext context;
    private VeriSetiServisi veriSetiServisi;
    private PcaAnalizServisi pcaAnalizServisi;
    private GorsellestirmeServisi gorsellestirmeServisi;
    private PerformansMetrikToplayici metrikToplayici;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext(UygulamaKonfigurasyonu.class);
        veriSetiServisi = context.getBean(VeriSetiServisi.class);
        pcaAnalizServisi = context.getBean(PcaAnalizServisi.class);
        gorsellestirmeServisi = context.getBean(GorsellestirmeServisi.class);
        metrikToplayici = context.getBean(PerformansMetrikToplayici.class);
        metrikToplayici.sifirla();
    }

    @AfterEach
    void tearDown() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    void veriSetiYuklemeVeIstatistikDogrulugu() {
        IrisVeriSeti veriSeti = veriSetiServisi.irisVeriSetiniYukle("classpath:data/iris.csv");
        assertEquals(150, veriSeti.ornekSayisi());
        assertEquals(4, veriSeti.ozellikSayisi());

        Map<String, Long> dagilim = veriSeti.turDagilimi();
        assertEquals(50L, dagilim.get("Iris-setosa"));
        assertEquals(50L, dagilim.get("Iris-versicolor"));
        assertEquals(50L, dagilim.get("Iris-virginica"));

        List<OzellikIstatistigi> ist = veriSeti.genelIstatistikler();
        assertEquals(5.8433, ist.get(0).getOrtalama(), 1e-3);
        assertEquals(3.0540, ist.get(1).getOrtalama(), 1e-3);
        assertEquals(3.7587, ist.get(2).getOrtalama(), 1e-3);
        assertEquals(1.1987, ist.get(3).getOrtalama(), 1e-3);
    }

    @Test
    void zScoreOnIslemeDogrulugu() {
        IrisVeriSeti veriSeti = veriSetiServisi.irisVeriSetiniYukle("classpath:data/iris.csv");
        double[][] z = veriSetiServisi.onIslemeUygula(veriSeti);

        assertEquals(150, z.length);
        assertEquals(4, z[0].length);

        for (int j = 0; j < 4; j++) {
            double top = 0.0;
            for (double[] row : z) {
                top += row[j];
            }
            double ort = top / z.length;
            assertEquals(0.0, ort, 1e-10);

            double kare = 0.0;
            for (double[] row : z) {
                kare += (row[j] - ort) * (row[j] - ort);
            }
            double std = Math.sqrt(kare / (z.length - 1));
            assertEquals(1.0, std, 1e-10);
        }
    }

    @Test
    void kovaryansVePcaMatematikselDogruluk() {
        IrisVeriSeti veriSeti = veriSetiServisi.irisVeriSetiniYukle("classpath:data/iris.csv");
        double[][] z = veriSetiServisi.onIslemeUygula(veriSeti);
        double[][] kov = pcaAnalizServisi.kovaryansMatrisiHesapla(z);

        // Kovaryans matrisi simetrik ve köşegenleri 1.0 olmalı
        for (int i = 0; i < 4; i++) {
            assertEquals(1.0, kov[i][i], 1e-10);
            for (int j = 0; j < 4; j++) {
                assertEquals(kov[i][j], kov[j][i], 1e-10);
            }
        }

        PcaSonucu sonuc = pcaAnalizServisi.pcaUygula(veriSeti, z, kov, 2);
        double[] ozdegerler = sonuc.getOzdegerler();
        double ozdegerToplami = 0.0;
        for (int i = 0; i < ozdegerler.length; i++) {
            ozdegerToplami += ozdegerler[i];
            if (i > 0) {
                assertTrue(ozdegerler[i - 1] >= ozdegerler[i], "Özdeğerler azalan sıralı olmalı");
            }
        }
        assertEquals(4.0, ozdegerToplami, 1e-8);
        assertTrue(sonuc.getKumulatifVaryansOranlari()[1] > 0.95,
                "PC1 + PC2 kümülatif varyans oranı %95 üzerinde olmalı");

        // PC1 ve PC2 özvektörleri ortogonal olmalı (iç çarpım ≈ 0)
        double[][] vec = sonuc.getOzvektorler();
        double icCarpim = 0.0;
        for (int r = 0; r < 4; r++) {
            icCarpim += vec[r][0] * vec[r][1];
        }
        assertEquals(0.0, icCarpim, 1e-10);
        assertEquals(150, sonuc.getDonusturulmusVeri().length);
        assertEquals(2, sonuc.getDonusturulmusVeri()[0].length);
    }

    @Test
    void springAopProxyVeVeriDogrulamaKontrolleri() {
        assertTrue(AopUtils.isAopProxy(veriSetiServisi));
        assertTrue(AopUtils.isAopProxy(pcaAnalizServisi));
        assertTrue(AopUtils.isAopProxy(gorsellestirmeServisi));

        assertThrows(VeriDogrulamaHatasi.class, () -> veriSetiServisi.veriSetiniIncele(null));

        IrisVeriSeti negatifVeri = new IrisVeriSeti(List.of(
                new IrisOrnegi(5.1, -0.5, 1.4, 0.2, "Iris-setosa"),
                new IrisOrnegi(4.9, 3.0, 1.4, 0.2, "Iris-setosa")
        ));
        assertThrows(VeriDogrulamaHatasi.class, () -> veriSetiServisi.onIslemeUygula(negatifVeri));

        double[][] nanMatris = {
                {0.1, Double.NaN, 0.2, 0.3},
                {0.4, 0.5, 0.6, 0.7}
        };
        assertThrows(VeriDogrulamaHatasi.class, () -> pcaAnalizServisi.kovaryansMatrisiHesapla(nanMatris));

        IrisVeriSeti gecerli = veriSetiServisi.irisVeriSetiniYukle("classpath:data/iris.csv");
        double[][] z = veriSetiServisi.onIslemeUygula(gecerli);
        double[][] kov = pcaAnalizServisi.kovaryansMatrisiHesapla(z);
        assertThrows(VeriDogrulamaHatasi.class, () -> pcaAnalizServisi.pcaUygula(gecerli, z, kov, 0));
        assertThrows(VeriDogrulamaHatasi.class, () -> pcaAnalizServisi.pcaUygula(gecerli, z, kov, 5));

        assertThrows(VeriYuklemeHatasi.class, () -> veriSetiServisi.irisVeriSetiniYukle("olmayan_dosya.csv"));
    }

    @Test
    void performansMetrikToplayiciSayacDogrulamasi() {
        veriSetiServisi.irisVeriSetiniYukle("classpath:data/iris.csv");
        assertThrows(VeriYuklemeHatasi.class, () -> veriSetiServisi.irisVeriSetiniYukle("olmayan.csv"));

        MetodPerformansMetrigi metrik = metrikToplayici.metodMetrigiGetir("VeriSetiServisi.irisVeriSetiniYukle");
        assertNotNull(metrik);
        assertEquals(2L, metrik.getCagriSayisi());
        assertEquals(1L, metrik.getBasariliSayisi());
        assertEquals(1L, metrik.getHataliSayisi());
        assertTrue(metrik.getToplamSureNs() > 0);
        assertTrue(metrikToplayici.ozetRaporuOlustur().contains("VeriSetiServisi.irisVeriSetiniYukle"));
    }

    @Test
    void gorsellestirmeVeCsvCiktilariUretilir(@TempDir Path tempDir) throws Exception {
        IrisVeriSeti veriSeti = veriSetiServisi.irisVeriSetiniYukle("classpath:data/iris.csv");
        double[][] z = veriSetiServisi.onIslemeUygula(veriSeti);
        double[][] kov = pcaAnalizServisi.kovaryansMatrisiHesapla(z);
        PcaSonucu sonuc = pcaAnalizServisi.pcaUygula(veriSeti, z, kov, 2);

        Path csv = tempDir.resolve("pca.csv");
        Path scatter = tempDir.resolve("scatter.png");
        Path scree = tempDir.resolve("scree.png");
        Path perf = tempDir.resolve("perf.png");

        pcaAnalizServisi.sonuclariCsvOlarakKaydet(sonuc, csv.toString());
        gorsellestirmeServisi.pcaDagilimGrafigiOlustur(sonuc, scatter.toString());
        gorsellestirmeServisi.screePlotOlustur(sonuc, scree.toString());
        gorsellestirmeServisi.performansGrafigiOlustur(metrikToplayici.tumMetrikleriGetir(), perf.toString());

        assertTrue(Files.exists(csv) && Files.size(csv) > 1000);
        assertTrue(Files.exists(scatter) && Files.size(scatter) > 5000);
        assertTrue(Files.exists(scree) && Files.size(scree) > 5000);
        assertTrue(Files.exists(perf) && Files.size(perf) > 5000);
    }
}
