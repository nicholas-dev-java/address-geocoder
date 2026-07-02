package com.geocoder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO ответа REST API со сравнением координат провайдеров.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeocodingComparisonResponse {

    /** Идентификатор сохранённой записи. */
    private Long id;

    /** Исходный текстовый адрес. */
    private String address;

    /** Координаты, полученные от Yandex. */
    private CoordinatesDto yandexCoordinates;

    /** Координаты, полученные от Dadata. */
    private CoordinatesDto dadataCoordinates;

    /** Расстояние между координатами в метрах. */
    private double distanceMeters;

    /** Дата и время сохранения результата. */
    private LocalDateTime createdAt;
}
