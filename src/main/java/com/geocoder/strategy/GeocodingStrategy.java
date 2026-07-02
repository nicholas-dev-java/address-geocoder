package com.geocoder.strategy;

import com.geocoder.dto.CoordinatesDto;

/**
 * Стратегия геокодирования адреса через внешний провайдер.
 */
public interface GeocodingStrategy {

    /**
     * Возвращает провайдера, реализуемого данной стратегией.
     *
     * @return тип провайдера
     */
    GeocodingProvider getProvider();

    /**
     * Преобразует текстовый адрес в координаты.
     *
     * @param address текстовый адрес
     * @return широта и долгота
     */
    CoordinatesDto geocode(String address);
}
