package com.iris.pca.exception;

/**
 * AOP veri doğrulama kontrolleri başarısız olduğunda fırlatılan çalışma zamanı istisnası.
 */
public class VeriDogrulamaHatasi extends RuntimeException {
    public VeriDogrulamaHatasi(String message) {
        super(message);
    }

    public VeriDogrulamaHatasi(String message, Throwable cause) {
        super(message, cause);
    }
}
