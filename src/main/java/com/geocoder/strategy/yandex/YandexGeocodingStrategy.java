package com.geocoder.strategy.yandex;

import com.geocoder.config.YandexApiProperties;
import com.geocoder.dto.CoordinatesDto;
import com.geocoder.exception.ExternalApiException;
import com.geocoder.exception.GeocodingNotFoundException;
import com.geocoder.strategy.GeocodingProvider;
import com.geocoder.strategy.GeocodingStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Стратегия геокодирования через Yandex Geocoder API.
 */
@Component
@RequiredArgsConstructor
public class YandexGeocodingStrategy implements GeocodingStrategy {

    private final WebClient yandexWebClient;
    private final YandexApiProperties properties;

    /**
     * {@inheritDoc}
     */
    @Override
    public GeocodingProvider getProvider() {
        return GeocodingProvider.YANDEX;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CoordinatesDto geocode(String address) {
        if (!StringUtils.hasText(properties.getKey())) {
            throw new ExternalApiException(getProvider().getDisplayName(), "API-ключ Yandex не настроен");
        }

        try {
            YandexGeocodeResponse response = yandexWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("apikey", properties.getKey())
                            .queryParam("geocode", address)
                            .queryParam("format", "json")
                            .queryParam("results", 1)
                            .build())
                    .retrieve()
                    .bodyToMono(YandexGeocodeResponse.class)
                    .block();

            return parseCoordinates(response, address);
        } catch (GeocodingNotFoundException ex) {
            throw ex;
        } catch (WebClientResponseException ex) {
            throw new ExternalApiException(getProvider().getDisplayName(),
                    "Yandex API вернул статус %d".formatted(ex.getStatusCode().value()), ex);
        } catch (Exception ex) {
            throw new ExternalApiException(getProvider().getDisplayName(), "Не удалось вызвать Yandex Geocoder API", ex);
        }
    }

    /**
     * Извлекает координаты из ответа Yandex Geocoder API.
     *
     * @param response ответ API
     * @param address  исходный адрес (для сообщений об ошибках)
     * @return координаты точки
     */
    private CoordinatesDto parseCoordinates(YandexGeocodeResponse response, String address) {
        if (response == null
                || response.getResponse() == null
                || response.getResponse().getGeoObjectCollection() == null
                || response.getResponse().getGeoObjectCollection().getFeatureMember() == null
                || response.getResponse().getGeoObjectCollection().getFeatureMember().isEmpty()) {
            throw new GeocodingNotFoundException(getProvider().getDisplayName(), address);
        }

        String pos = response.getResponse()
                .getGeoObjectCollection()
                .getFeatureMember()
                .get(0)
                .getGeoObject()
                .getPoint()
                .getPos();

        if (!StringUtils.hasText(pos)) {
            throw new GeocodingNotFoundException(getProvider().getDisplayName(), address);
        }

        String[] parts = pos.trim().split("\\s+");
        if (parts.length != 2) {
            throw new GeocodingNotFoundException(getProvider().getDisplayName(), address);
        }

        return CoordinatesDto.builder()
                .latitude(Double.parseDouble(parts[1]))
                .longitude(Double.parseDouble(parts[0]))
                .build();
    }
}
