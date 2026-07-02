package com.geocoder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO географических координат.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoordinatesDto {

    /** Широта. */
    private double latitude;

    /** Долгота. */
    private double longitude;
}
