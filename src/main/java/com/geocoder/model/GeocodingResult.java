package com.geocoder.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * JPA-сущность результата сравнения геокодирования.
 */
@Entity
@Table(name = "geocoding_results")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeocodingResult {

    /** Идентификатор записи. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Исходный текстовый адрес. */
    @Column(nullable = false, length = 512)
    private String address;

    /** Широта, полученная от Yandex. */
    @Column(nullable = false)
    private double yandexLatitude;

    /** Долгота, полученная от Yandex. */
    @Column(nullable = false)
    private double yandexLongitude;

    /** Широта, полученная от Dadata. */
    @Column(nullable = false)
    private double dadataLatitude;

    /** Долгота, полученная от Dadata. */
    @Column(nullable = false)
    private double dadataLongitude;

    /** Расстояние между координатами в метрах. */
    @Column(nullable = false)
    private double distanceMeters;

    /** Дата и время сохранения записи. */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Заполняет дату создания перед сохранением в БД.
     */
    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
