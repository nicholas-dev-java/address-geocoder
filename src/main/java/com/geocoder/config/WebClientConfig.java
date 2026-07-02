package com.geocoder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Конфигурация HTTP-клиентов для внешних API.
 */
@Configuration
public class WebClientConfig {

    /**
     * WebClient для Yandex Geocoder API.
     *
     * @param properties настройки Yandex API
     * @return настроенный клиент
     */
    @Bean
    public WebClient yandexWebClient(YandexApiProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .filter(logRequest("Yandex"))
                .filter(logResponse("Yandex"))
                .build();
    }

    /**
     * WebClient для Dadata API.
     *
     * @param properties настройки Dadata API
     * @return настроенный клиент
     */
    @Bean
    public WebClient dadataWebClient(DadataApiProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Token " + properties.getToken())
                .defaultHeader("X-Secret", properties.getSecret())
                .filter(logRequest("Dadata"))
                .filter(logResponse("Dadata"))
                .build();
    }

    /**
     * Фильтр логирования исходящих HTTP-запросов.
     *
     * @param clientName имя клиента для логов
     * @return фильтр WebClient
     */
    private ExchangeFilterFunction logRequest(String clientName) {
        return ExchangeFilterFunction.ofRequestProcessor(request -> Mono.just(request));
    }

    /**
     * Фильтр логирования HTTP-ответов.
     *
     * @param clientName имя клиента для логов
     * @return фильтр WebClient
     */
    private ExchangeFilterFunction logResponse(String clientName) {
        return ExchangeFilterFunction.ofResponseProcessor(response -> Mono.just(response));
    }
}
