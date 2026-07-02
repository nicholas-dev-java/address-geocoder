package com.geocoder.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Параметры расчёта расстояния по формуле Haversine из {@code application.yml}.
 */
@ConfigurationProperties(prefix = "distance.calculation")
@Getter
@Setter
public class DistanceCalculationProperties {

    /** Радиус Земли в метрах. */
    private double earthRadiusMeters;

    /** Делитель для половинных углов в формуле Haversine. */
    private double haversineHalfAngleDivisor;

    /** Множитель центрального угла. */
    private double centralAngleMultiplier;

    /** Количество знаков после запятой при округлении. */
    private int decimalPlaces;
}
