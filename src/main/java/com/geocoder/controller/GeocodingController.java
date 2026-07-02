package com.geocoder.controller;

import com.geocoder.dto.AddressRequest;
import com.geocoder.dto.GeocodingComparisonResponse;
import com.geocoder.service.GeocodingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API для геокодирования и сравнения координат.
 */
@RestController
@RequestMapping("/api/v1/geocoding")
@RequiredArgsConstructor
public class GeocodingController {

    private final GeocodingService geocodingService;

    /**
     * Принимает адрес, сравнивает координаты провайдеров и сохраняет результат.
     *
     * @param request запрос с текстовым адресом
     * @return сравнение координат и расстояние между ними
     */
    @PostMapping("/compare")
    @ResponseStatus(HttpStatus.CREATED)
    public GeocodingComparisonResponse compare(@Valid @RequestBody AddressRequest request) {
        return geocodingService.compareAndSave(request.getAddress().trim());
    }

    /**
     * Возвращает сохранённый результат сравнения по идентификатору.
     *
     * @param id идентификатор записи в БД
     * @return сохранённый результат сравнения
     */
    @GetMapping("/{id}")
    public GeocodingComparisonResponse getById(@PathVariable Long id) {
        return geocodingService.findById(id);
    }
}
