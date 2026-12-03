package com.iris.pca.exception;

/**
 * Veri seti dosyasının okunması veya ayrıştırılması sırasında oluşan hataları temsil eder.
 */
public class VeriYuklemeHatasi extends RuntimeException {
    public VeriYuklemeHatasi(String message) {
        super(message);
    }

    public VeriYuklemeHatasi(String message, Throwable cause) {
        super(message, cause);
    }
}
