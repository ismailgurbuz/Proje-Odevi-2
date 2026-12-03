package com.iris.pca.model;

import java.util.Locale;

/**
 * Tek bir Iris çiçeği gözlemini (4 sayısal özellik ve tür etiketi) temsil eder.
 */
public class IrisOrnegi {
    private final double sepalLength;
    private final double sepalWidth;
    private final double petalLength;
    private final double petalWidth;
    private final String tur;

    public IrisOrnegi(double sepalLength, double sepalWidth, double petalLength, double petalWidth, String tur) {
        this.sepalLength = sepalLength;
        this.sepalWidth = sepalWidth;
        this.petalLength = petalLength;
        this.petalWidth = petalWidth;
        this.tur = tur;
    }

    public double getSepalLength() {
        return sepalLength;
    }

    public double getSepalWidth() {
        return sepalWidth;
    }

    public double getPetalLength() {
        return petalLength;
    }

    public double getPetalWidth() {
        return petalWidth;
    }

    public String getTur() {
        return tur;
    }

    public double[] ozellikDizisi() {
        return new double[]{sepalLength, sepalWidth, petalLength, petalWidth};
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "IrisOrnegi[sepal=(%.2f, %.2f), petal=(%.2f, %.2f), tur=%s]",
                sepalLength, sepalWidth, petalLength, petalWidth, tur);
    }
}
