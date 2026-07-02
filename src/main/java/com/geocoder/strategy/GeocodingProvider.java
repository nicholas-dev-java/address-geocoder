package com.geocoder.strategy;

/**
 * Поддерживаемые провайдеры геокодирования.
 */
public enum GeocodingProvider {

    YANDEX("Яндекс.Карты"),
    DADATA("Dadata");

    private final String displayName;

    /**
     * @param displayName человекочитаемое имя провайдера
     */
    GeocodingProvider(String displayName) {
        this.displayName = displayName;
    }

    /**
     * @return человекочитаемое имя провайдера
     */
    public String getDisplayName() {
        return displayName;
    }
}
