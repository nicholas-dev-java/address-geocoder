package com.geocoder.service;

import com.geocoder.dto.CoordinatesDto;
import com.geocoder.dto.GeocodingComparisonResponse;
import com.geocoder.exception.GeocodingNotFoundException;
import com.geocoder.model.GeocodingResult;
import com.geocoder.repository.GeocodingResultRepository;
import com.geocoder.strategy.GeocodingProvider;
import com.geocoder.strategy.GeocodingStrategyRegistry;
import com.geocoder.util.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис геокодирования: координирует вызовы провайдеров, расчёт расстояния и сохранение в БД.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GeocodingService {

    private final GeocodingStrategyRegistry strategyRegistry;
    private final GeocodingResultRepository repository;
    private final DistanceCalculator distanceCalculator;

    /**
     * Геокодирует адрес через Yandex и Dadata, рассчитывает расстояние и сохраняет результат.
     *
     * @param address текстовый адрес
     * @return сравнение координат и расстояние между ними
     */
    @Transactional
    public GeocodingComparisonResponse compareAndSave(String address) {
        log.info("Геокодирование адреса: {}", address);

        CoordinatesDto yandexCoordinates = strategyRegistry.get(GeocodingProvider.YANDEX).geocode(address);
        CoordinatesDto dadataCoordinates = strategyRegistry.get(GeocodingProvider.DADATA).geocode(address);
        double distanceMeters = distanceCalculator.calculateMeters(yandexCoordinates, dadataCoordinates);

        GeocodingResult entity = GeocodingResult.builder()
                .address(address)
                .yandexLatitude(yandexCoordinates.getLatitude())
                .yandexLongitude(yandexCoordinates.getLongitude())
                .dadataLatitude(dadataCoordinates.getLatitude())
                .dadataLongitude(dadataCoordinates.getLongitude())
                .distanceMeters(distanceMeters)
                .build();

        GeocodingResult saved = repository.save(entity);
        log.info("Сохранён результат геокодирования id={}, расстояние={} м", saved.getId(), distanceMeters);

        return toResponse(saved, yandexCoordinates, dadataCoordinates);
    }

    /**
     * Возвращает ранее сохранённый результат сравнения по идентификатору.
     *
     * @param id идентификатор записи в БД
     * @return сохранённый результат сравнения
     */
    @Transactional(readOnly = true)
    public GeocodingComparisonResponse findById(Long id) {
        GeocodingResult result = repository.findById(id)
                .orElseThrow(() -> new GeocodingNotFoundException("Запись с id=%d не найдена".formatted(id)));

        return toResponse(
                result,
                CoordinatesDto.builder()
                        .latitude(result.getYandexLatitude())
                        .longitude(result.getYandexLongitude())
                        .build(),
                CoordinatesDto.builder()
                        .latitude(result.getDadataLatitude())
                        .longitude(result.getDadataLongitude())
                        .build()
        );
    }

    /**
     * Преобразует сущность БД в DTO ответа API.
     *
     * @param result             сохранённая запись
     * @param yandexCoordinates  координаты Yandex
     * @param dadataCoordinates  координаты Dadata
     * @return DTO для REST-ответа
     */
    private GeocodingComparisonResponse toResponse(
            GeocodingResult result,
            CoordinatesDto yandexCoordinates,
            CoordinatesDto dadataCoordinates) {
        return GeocodingComparisonResponse.builder()
                .id(result.getId())
                .address(result.getAddress())
                .yandexCoordinates(yandexCoordinates)
                .dadataCoordinates(dadataCoordinates)
                .distanceMeters(result.getDistanceMeters())
                .createdAt(result.getCreatedAt())
                .build();
    }
}
