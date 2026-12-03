package com.iris.pca.model;

import java.util.Collections;
import java.util.List;

/**
 * Temel Bileşenler Analizi (PCA) işleminin tüm matematiksel çıktılarını ve
 * dönüştürülmüş veri matrisini saklar.
 */
public class PcaSonucu {
    private final String[] ozellikAdlari;
    private final double[][] standartMatris;
    private final double[] ozellikOrtalamalari;
    private final double[] ozellikStandartSapmalari;
    private final double[][] kovaryansMatrisi;
    private final double[] ozdegerler;
    private final double[][] ozvektorler;
    private final double[] aciklananVaryansOranlari;
    private final double[] kumulatifVaryansOranlari;
    private final double[][] donusturulmusVeri;
    private final List<String> turler;
    private final int bilesenSayisi;

    public PcaSonucu(
            String[] ozellikAdlari,
            double[][] standartMatris,
            double[] ozellikOrtalamalari,
            double[] ozellikStandartSapmalari,
            double[][] kovaryansMatrisi,
            double[] ozdegerler,
            double[][] ozvektorler,
            double[] aciklananVaryansOranlari,
            double[] kumulatifVaryansOranlari,
            double[][] donusturulmusVeri,
            List<String> turler,
            int bilesenSayisi) {
        this.ozellikAdlari = ozellikAdlari.clone();
        this.standartMatris = matrisKopyala(standartMatris);
        this.ozellikOrtalamalari = ozellikOrtalamalari.clone();
        this.ozellikStandartSapmalari = ozellikStandartSapmalari.clone();
        this.kovaryansMatrisi = matrisKopyala(kovaryansMatrisi);
        this.ozdegerler = ozdegerler.clone();
        this.ozvektorler = matrisKopyala(ozvektorler);
        this.aciklananVaryansOranlari = aciklananVaryansOranlari.clone();
        this.kumulatifVaryansOranlari = kumulatifVaryansOranlari.clone();
        this.donusturulmusVeri = matrisKopyala(donusturulmusVeri);
        this.turler = Collections.unmodifiableList(turler);
        this.bilesenSayisi = bilesenSayisi;
    }

    private static double[][] matrisKopyala(double[][] kaynak) {
        double[][] kopya = new double[kaynak.length][];
        for (int i = 0; i < kaynak.length; i++) {
            kopya[i] = kaynak[i].clone();
        }
        return kopya;
    }

    public String[] getOzellikAdlari() {
        return ozellikAdlari.clone();
    }

    public double[][] getStandartMatris() {
        return matrisKopyala(standartMatris);
    }

    public double[] getOzellikOrtalamalari() {
        return ozellikOrtalamalari.clone();
    }

    public double[] getOzellikStandartSapmalari() {
        return ozellikStandartSapmalari.clone();
    }

    public double[][] getKovaryansMatrisi() {
        return matrisKopyala(kovaryansMatrisi);
    }

    public double[] getOzdegerler() {
        return ozdegerler.clone();
    }

    public double[][] getOzvektorler() {
        return matrisKopyala(ozvektorler);
    }

    public double[] getAciklananVaryansOranlari() {
        return aciklananVaryansOranlari.clone();
    }

    public double[] getKumulatifVaryansOranlari() {
        return kumulatifVaryansOranlari.clone();
    }

    public double[][] getDonusturulmusVeri() {
        return matrisKopyala(donusturulmusVeri);
    }

    public List<String> getTurler() {
        return turler;
    }

    public int getBilesenSayisi() {
        return bilesenSayisi;
    }
}
