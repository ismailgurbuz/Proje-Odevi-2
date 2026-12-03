package com.iris.pca.model;

/**
 * Bir sayısal özellik için temel tanımlayıcı istatistikleri tutar.
 */
public class OzellikIstatistigi {
    private final String ozellikAdi;
    private final int adet;
    private final double min;
    private final double max;
    private final double ortalama;
    private final double standartSapma;

    public OzellikIstatistigi(String ozellikAdi, int adet, double min, double max, double ortalama, double standartSapma) {
        this.ozellikAdi = ozellikAdi;
        this.adet = adet;
        this.min = min;
        this.max = max;
        this.ortalama = ortalama;
        this.standartSapma = standartSapma;
    }

    public String getOzellikAdi() {
        return ozellikAdi;
    }

    public int getAdet() {
        return adet;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getOrtalama() {
        return ortalama;
    }

    public double getStandartSapma() {
        return standartSapma;
    }
}
