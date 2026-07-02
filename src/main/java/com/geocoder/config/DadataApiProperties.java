package com.geocoder.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки Dadata API из {@code application.yml}.
 */
@ConfigurationProperties(prefix = "dadata.api")
@Getter
@Setter
public class DadataApiProperties {

    /** Токен авторизации Dadata. */
    private String token;

    /** Секретный ключ Dadata. */
    private String secret;

    /** Базовый URL Dadata API. */
    private String baseUrl;
}
