package com.iris.pca.service.impl;

import com.iris.pca.annotation.Logla;
import com.iris.pca.annotation.PerformansIzle;
import com.iris.pca.annotation.VeriDogrula;
import com.iris.pca.annotation.ZamanOlc;
import com.iris.pca.exception.PcaHesaplamaHatasi;
import com.iris.pca.model.IrisOrnegi;
import com.iris.pca.model.IrisVeriSeti;
import com.iris.pca.model.OzellikIstatistigi;
import com.iris.pca.model.PcaSonucu;
import com.iris.pca.service.PcaAnalizServisi;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * PcaAnalizServisi arayüzünün Apache Commons Math3 kullanarak
 * kovaryans matrisi ve özdeğer ayrıştırması (EigenDecomposition) tabanlı PCA implementasyonu.
 */
@Service
public class PcaAnalizServisiImpl implements PcaAnalizServisi {

    @Override
    @Logla(aciklama = "Standartlaştırılmış veri üzerinden kovaryans matrisi hesaplanması")
    @ZamanOlc(esikMs = 200)
    @VeriDogrula
    @PerformansIzle
    public double[][] kovaryansMatrisiHesapla(double[][] standartMatris) {
        int n = standartMatris.length;
        if (n < 2) {
            throw new PcaHesaplamaHatasi("Kovaryans matrisi için en az 2 gözlem gereklidir.");
        }
        RealMatrix z = new Array2DRowRealMatrix(standartMatris, false);
        RealMatrix kovaryans = z.transpose().multiply(z).scalarMultiply(1.0 / (n - 1));
        return kovaryans.getData();
    }

    @Override
    @Logla(aciklama = "Özdeğer/özvektör ayrıştırması ve PCA projeksiyonu")
    @ZamanOlc(esikMs = 300)
    @VeriDogrula
    @PerformansIzle
    public PcaSonucu pcaUygula(IrisVeriSeti veriSeti, double[][] standartMatris, double[][] kovaryansMatrisi, int bilesenSayisi) {
        int ozellikSayisi = kovaryansMatrisi.length;
        if (kovaryansMatrisi[0].length != ozellikSayisi) {
            throw new PcaHesaplamaHatasi("Kovaryans matrisi kare olmalıdır.");
        }
        if (bilesenSayisi < 1 || bilesenSayisi > ozellikSayisi) {
            throw new PcaHesaplamaHatasi("Geçersiz bileşen sayısı: " + bilesenSayisi);
        }

        RealMatrix kovMatris = new Array2DRowRealMatrix(kovaryansMatrisi, false);
        EigenDecomposition eigen = new EigenDecomposition(kovMatris);

        double[] hamOzdegerler = eigen.getRealEigenvalues();
        Integer[] siraliIndeksler = new Integer[ozellikSayisi];
        for (int i = 0; i < ozellikSayisi; i++) {
            siraliIndeksler[i] = i;
        }
        Arrays.sort(siraliIndeksler, (a, b) -> Double.compare(hamOzdegerler[b], hamOzdegerler[a]));

        double[] siraliOzdegerler = new double[ozellikSayisi];
        double[][] siraliOzvektorler = new double[ozellikSayisi][ozellikSayisi];
        double toplamVaryans = 0.0;

        for (int k = 0; k < ozellikSayisi; k++) {
            int idx = siraliIndeksler[k];
            double deger = Math.max(0.0, hamOzdegerler[idx]);
            siraliOzdegerler[k] = deger;
            toplamVaryans += deger;

            RealVector vektor = eigen.getEigenvector(idx);
            double[] dizi = vektor.toArray();
            // İşaret standardizasyonu: en büyük mutlak değer pozitif olsun
            int maxMutlakIdx = 0;
            for (int r = 1; r < dizi.length; r++) {
                if (Math.abs(dizi[r]) > Math.abs(dizi[maxMutlakIdx])) {
                    maxMutlakIdx = r;
                }
            }
            double isaret = dizi[maxMutlakIdx] < 0 ? -1.0 : 1.0;
            for (int r = 0; r < ozellikSayisi; r++) {
                siraliOzvektorler[r][k] = dizi[r] * isaret;
            }
        }

        if (toplamVaryans <= 1e-12) {
            throw new PcaHesaplamaHatasi("Toplam varyans sıfıra yakın; PCA bileşenleri çıkarılamadı.");
        }

        double[] aciklananOranlar = new double[ozellikSayisi];
        double[] kumulatifOranlar = new double[ozellikSayisi];
        double kumulatif = 0.0;
        for (int k = 0; k < ozellikSayisi; k++) {
            aciklananOranlar[k] = siraliOzdegerler[k] / toplamVaryans;
            kumulatif += aciklananOranlar[k];
            kumulatifOranlar[k] = kumulatif;
        }

        // İlk k özvektörü alarak Y = Z * W_k projeksiyonunu hesapla
        RealMatrix wMatris = new Array2DRowRealMatrix(ozellikSayisi, bilesenSayisi);
        for (int r = 0; r < ozellikSayisi; r++) {
            for (int c = 0; c < bilesenSayisi; c++) {
                wMatris.setEntry(r, c, siraliOzvektorler[r][c]);
            }
        }
        RealMatrix zMatris = new Array2DRowRealMatrix(standartMatris, false);
        double[][] donusturulmusVeri = zMatris.multiply(wMatris).getData();

        List<OzellikIstatistigi> istatistikler = veriSeti.genelIstatistikler();
        double[] ortalamalar = new double[ozellikSayisi];
        double[] stdSapmalar = new double[ozellikSayisi];
        for (int j = 0; j < ozellikSayisi; j++) {
            ortalamalar[j] = istatistikler.get(j).getOrtalama();
            stdSapmalar[j] = istatistikler.get(j).getStandartSapma();
        }

        List<String> turler = new ArrayList<>(veriSeti.ornekSayisi());
        for (IrisOrnegi ornek : veriSeti.getOrnekler()) {
            turler.add(ornek.getTur());
        }

        return new PcaSonucu(
                veriSeti.getOzellikAdlari(),
                standartMatris,
                ortalamalar,
                stdSapmalar,
                kovaryansMatrisi,
                siraliOzdegerler,
                siraliOzvektorler,
                aciklananOranlar,
                kumulatifOranlar,
                donusturulmusVeri,
                turler,
                bilesenSayisi
        );
    }

    @Override
    @Logla(aciklama = "PCA projeksiyon sonuçlarının CSV dosyasına kaydedilmesi")
    @ZamanOlc(esikMs = 300)
    @PerformansIzle
    public void sonuclariCsvOlarakKaydet(PcaSonucu sonuc, String dosyaYolu) {
        StringBuilder sb = new StringBuilder();
        sb.append("sample_id,species");
        for (int k = 1; k <= sonuc.getBilesenSayisi(); k++) {
            sb.append(",PC").append(k);
        }
        sb.append(System.lineSeparator());

        double[][] veri = sonuc.getDonusturulmusVeri();
        List<String> turler = sonuc.getTurler();
        for (int i = 0; i < veri.length; i++) {
            sb.append(i + 1).append(",").append(turler.get(i));
            for (int k = 0; k < sonuc.getBilesenSayisi(); k++) {
                sb.append(String.format(Locale.US, ",%.6f", veri[i][k]));
            }
            sb.append(System.lineSeparator());
        }

        try {
            Path path = Path.of(dosyaYolu);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PcaHesaplamaHatasi("PCA CSV sonuç dosyası yazılamadı: " + dosyaYolu, e);
        }
    }
}
