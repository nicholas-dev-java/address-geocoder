package com.geocoder.exception;

/**
 * Исключение, когда координаты для адреса не найдены.
 */
public class GeocodingNotFoundException extends RuntimeException {

    /**
     * @param provider имя провайдера или источника данных
     * @param address  адрес, для которого не найдены координаты
     */
    public GeocodingNotFoundException(String provider, String address) {
        super("Координаты для адреса «%s» не найдены (источник: %s)".formatted(address, provider));
    }

    /**
     * @param message описание ошибки
     */
    public GeocodingNotFoundException(String message) {
        super(message);
    }
}
