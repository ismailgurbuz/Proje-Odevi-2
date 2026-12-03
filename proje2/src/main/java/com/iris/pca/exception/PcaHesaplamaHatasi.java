package com.iris.pca.exception;

/**
 * PCA matris işlemleri, özdeğer ayrıştırması veya projeksiyon sırasında oluşan hataları temsil eder.
 */
public class PcaHesaplamaHatasi extends RuntimeException {
    public PcaHesaplamaHatasi(String message) {
        super(message);
    }

    public PcaHesaplamaHatasi(String message, Throwable cause) {
        super(message, cause);
    }
}
