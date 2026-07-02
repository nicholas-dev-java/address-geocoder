package com.geocoder.repository;

import com.geocoder.model.GeocodingResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий для работы с результатами геокодирования в MySQL.
 */
@Repository
public interface GeocodingResultRepository extends JpaRepository<GeocodingResult, Long> {
}
