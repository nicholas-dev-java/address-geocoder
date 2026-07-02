package com.geocoder.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки Yandex Geocoder API из {@code application.yml}.
 */
@ConfigurationProperties(prefix = "yandex.api")
@Getter
@Setter
public class YandexApiProperties {

    /** API-ключ Yandex Geocoder. */
    private String key;

    /** Базовый URL Yandex Geocoder API. */
    private String baseUrl;
}
