package com.geocoder.exception;

/**
 * Исключение при ошибке вызова внешнего API геокодирования.
 */
public class ExternalApiException extends RuntimeException {

    private final String provider;

    /**
     * @param provider имя провайдера
     * @param message  описание ошибки
     */
    public ExternalApiException(String provider, String message) {
        super(message);
        this.provider = provider;
    }

    /**
     * @param provider имя провайдера
     * @param message  описание ошибки
     * @param cause    исходное исключение
     */
    public ExternalApiException(String provider, String message, Throwable cause) {
        super(message, cause);
        this.provider = provider;
    }

    /**
     * @return имя провайдера, вызвавшего ошибку
     */
    public String getProvider() {
        return provider;
    }
}
