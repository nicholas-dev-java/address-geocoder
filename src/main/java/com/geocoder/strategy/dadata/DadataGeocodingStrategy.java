package com.geocoder.strategy.dadata;

import com.geocoder.config.DadataApiProperties;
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
 * Стратегия геокодирования через Dadata Suggest API.
 */
@Component
@RequiredArgsConstructor
public class DadataGeocodingStrategy implements GeocodingStrategy {

    private static final String SUGGEST_PATH = "/suggestions/api/4_1/rs/suggest/address";

    private final WebClient dadataWebClient;
    private final DadataApiProperties properties;

    /**
     * {@inheritDoc}
     */
    @Override
    public GeocodingProvider getProvider() {
        return GeocodingProvider.DADATA;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CoordinatesDto geocode(String address) {
        if (!StringUtils.hasText(properties.getToken())) {
            throw new ExternalApiException(getProvider().getDisplayName(), "Токен Dadata API не настроен");
        }

        DadataSuggestRequest request = new DadataSuggestRequest();
        request.setQuery(address);
        request.setCount(1);

        try {
            DadataSuggestResponse response = dadataWebClient.post()
                    .uri(SUGGEST_PATH)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(DadataSuggestResponse.class)
                    .block();

            return parseCoordinates(response, address);
        } catch (GeocodingNotFoundException ex) {
            throw ex;
        } catch (WebClientResponseException ex) {
            throw new ExternalApiException(getProvider().getDisplayName(),
                    "Dadata API вернул статус %d".formatted(ex.getStatusCode().value()), ex);
        } catch (Exception ex) {
            throw new ExternalApiException(getProvider().getDisplayName(), "Не удалось вызвать Dadata API", ex);
        }
    }

    /**
     * Извлекает координаты из ответа Dadata Suggest API.
     *
     * @param response ответ API
     * @param address  исходный адрес (для сообщений об ошибках)
     * @return координаты точки
     */
    private CoordinatesDto parseCoordinates(DadataSuggestResponse response, String address) {
        if (response == null
                || response.getSuggestions() == null
                || response.getSuggestions().isEmpty()
                || response.getSuggestions().get(0).getData() == null) {
            throw new GeocodingNotFoundException(getProvider().getDisplayName(), address);
        }

        DadataSuggestResponse.AddressData data = response.getSuggestions().get(0).getData();
        String lat = data.getGeoLat();
        String lon = data.getGeoLon();

        if (!StringUtils.hasText(lat) || !StringUtils.hasText(lon)) {
            throw new GeocodingNotFoundException(getProvider().getDisplayName(), address);
        }

        return CoordinatesDto.builder()
                .latitude(Double.parseDouble(lat))
                .longitude(Double.parseDouble(lon))
                .build();
    }
}
