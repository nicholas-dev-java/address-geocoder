package com.geocoder.util;

import com.geocoder.config.DistanceCalculationProperties;
import com.geocoder.dto.CoordinatesDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Расчёт расстояния между двумя географическими точками.
 */
@Component
@RequiredArgsConstructor
public class DistanceCalculator {

    private final DistanceCalculationProperties properties;

    /**
     * Вычисляет расстояние между двумя координатами по формуле Haversine.
     *
     * @param first  первая точка
     * @param second вторая точка
     * @return расстояние в метрах
     */
    public double calculateMeters(CoordinatesDto first, CoordinatesDto second) {
        double lat1 = Math.toRadians(first.getLatitude());
        double lat2 = Math.toRadians(second.getLatitude());
        double deltaLat = Math.toRadians(second.getLatitude() - first.getLatitude());
        double deltaLon = Math.toRadians(second.getLongitude() - first.getLongitude());

        double halfDeltaLat = deltaLat / properties.getHaversineHalfAngleDivisor();
        double halfDeltaLon = deltaLon / properties.getHaversineHalfAngleDivisor();

        double a = Math.sin(halfDeltaLat) * Math.sin(halfDeltaLat)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(halfDeltaLon) * Math.sin(halfDeltaLon);
        double c = properties.getCentralAngleMultiplier()
                * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double roundingFactor = Math.pow(10, properties.getDecimalPlaces());
        return Math.round(properties.getEarthRadiusMeters() * c * roundingFactor) / roundingFactor;
    }
}
