package com.iris.pca.model;

/**
 * Tek bir servis metoduna ait toplanan AOP performans metriklerini temsil eder.
 */
public class MetodPerformansMetrigi {
    private final String metodAdi;
    private long cagriSayisi;
    private long basariliSayisi;
    private long hataliSayisi;
    private long toplamSureNs;
    private long minSureNs = Long.MAX_VALUE;
    private long maksSureNs = Long.MIN_VALUE;
    private long toplamBellekDegisimiByte;
    private String sonHataMesaji;

    public MetodPerformansMetrigi(String metodAdi) {
        this.metodAdi = metodAdi;
    }

    public synchronized void kayitEkle(long sureNs, long bellekDegisimiByte, boolean basarili, String hataMesaji) {
        cagriSayisi++;
        if (basarili) {
            basariliSayisi++;
        } else {
            hataliSayisi++;
            sonHataMesaji = hataMesaji;
        }
        toplamSureNs += sureNs;
        if (sureNs < minSureNs) minSureNs = sureNs;
        if (sureNs > maksSureNs) maksSureNs = sureNs;
        toplamBellekDegisimiByte += bellekDegisimiByte;
    }

    public synchronized String getMetodAdi() {
        return metodAdi;
    }

    public synchronized long getCagriSayisi() {
        return cagriSayisi;
    }

    public synchronized long getBasariliSayisi() {
        return basariliSayisi;
    }

    public synchronized long getHataliSayisi() {
        return hataliSayisi;
    }

    public synchronized long getToplamSureNs() {
        return toplamSureNs;
    }

    public synchronized long getMinSureNs() {
        return cagriSayisi == 0 ? 0L : minSureNs;
    }

    public synchronized long getMaksSureNs() {
        return cagriSayisi == 0 ? 0L : maksSureNs;
    }

    public synchronized double getOrtalamaSureNs() {
        return cagriSayisi == 0 ? 0.0 : (double) toplamSureNs / cagriSayisi;
    }

    public synchronized double getToplamSureMs() {
        return toplamSureNs / 1_000_000.0;
    }

    public synchronized double getOrtalamaSureMs() {
        return getOrtalamaSureNs() / 1_000_000.0;
    }

    public synchronized double getMinSureMs() {
        return getMinSureNs() / 1_000_000.0;
    }

    public synchronized double getMaksSureMs() {
        return getMaksSureNs() / 1_000_000.0;
    }

    public synchronized double getOrtalamaSureUs() {
        return getOrtalamaSureNs() / 1_000.0;
    }

    public synchronized long getToplamBellekDegisimiByte() {
        return toplamBellekDegisimiByte;
    }

    public synchronized double getOrtalamaBellekDegisimiKb() {
        return cagriSayisi == 0 ? 0.0 : (toplamBellekDegisimiByte / (double) cagriSayisi) / 1024.0;
    }

    public synchronized String getSonHataMesaji() {
        return sonHataMesaji;
    }
}
