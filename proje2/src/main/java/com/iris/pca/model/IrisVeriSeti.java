package com.iris.pca.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Yüklenen Iris veri setini, özellik adlarını ve tanımlayıcı istatistik metotlarını kapsar.
 */
public class IrisVeriSeti {
    public static final String[] VARSAYILAN_OZELLIK_ADLARI = {
            "Sepal Length (cm)",
            "Sepal Width (cm)",
            "Petal Length (cm)",
            "Petal Width (cm)"
    };

    private final List<IrisOrnegi> ornekler;
    private final String[] ozellikAdlari;

    public IrisVeriSeti(List<IrisOrnegi> ornekler) {
        this(ornekler, VARSAYILAN_OZELLIK_ADLARI);
    }

    public IrisVeriSeti(List<IrisOrnegi> ornekler, String[] ozellikAdlari) {
        this.ornekler = ornekler == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(ornekler));
        this.ozellikAdlari = ozellikAdlari == null ? VARSAYILAN_OZELLIK_ADLARI : ozellikAdlari.clone();
    }

    public List<IrisOrnegi> getOrnekler() {
        return ornekler;
    }

    public String[] getOzellikAdlari() {
        return ozellikAdlari.clone();
    }

    public int ornekSayisi() {
        return ornekler.size();
    }

    public int ozellikSayisi() {
        return ozellikAdlari.length;
    }

    public double[][] ozellikMatrisi() {
        double[][] matris = new double[ornekler.size()][ozellikAdlari.length];
        for (int i = 0; i < ornekler.size(); i++) {
            matris[i] = ornekler.get(i).ozellikDizisi();
        }
        return matris;
    }

    public Map<String, Long> turDagilimi() {
        Map<String, Long> dagilim = new LinkedHashMap<>();
        for (IrisOrnegi ornek : ornekler) {
            dagilim.merge(ornek.getTur(), 1L, Long::sum);
        }
        return dagilim;
    }

    public List<OzellikIstatistigi> genelIstatistikler() {
        return istatistikHesapla(ornekler);
    }

    public Map<String, List<OzellikIstatistigi>> tureGoreIstatistikler() {
        Map<String, List<IrisOrnegi>> gruplar = new LinkedHashMap<>();
        for (IrisOrnegi ornek : ornekler) {
            gruplar.computeIfAbsent(ornek.getTur(), k -> new ArrayList<>()).add(ornek);
        }
        Map<String, List<OzellikIstatistigi>> sonuc = new LinkedHashMap<>();
        for (Map.Entry<String, List<IrisOrnegi>> entry : gruplar.entrySet()) {
            sonuc.put(entry.getKey(), istatistikHesapla(entry.getValue()));
        }
        return sonuc;
    }

    private List<OzellikIstatistigi> istatistikHesapla(List<IrisOrnegi> liste) {
        List<OzellikIstatistigi> istatistikler = new ArrayList<>();
        if (liste.isEmpty()) {
            return istatistikler;
        }
        int n = liste.size();
        for (int col = 0; col < ozellikAdlari.length; col++) {
            double min = Double.POSITIVE_INFINITY;
            double max = Double.NEGATIVE_INFINITY;
            double toplam = 0.0;
            for (IrisOrnegi ornek : liste) {
                double val = ornek.ozellikDizisi()[col];
                if (val < min) min = val;
                if (val > max) max = val;
                toplam += val;
            }
            double ortalama = toplam / n;
            double kareFarkToplam = 0.0;
            for (IrisOrnegi ornek : liste) {
                double fark = ornek.ozellikDizisi()[col] - ortalama;
                kareFarkToplam += fark * fark;
            }
            double stdSapma = n > 1 ? Math.sqrt(kareFarkToplam / (n - 1)) : 0.0;
            istatistikler.add(new OzellikIstatistigi(ozellikAdlari[col], n, min, max, ortalama, stdSapma));
        }
        return istatistikler;
    }
}
