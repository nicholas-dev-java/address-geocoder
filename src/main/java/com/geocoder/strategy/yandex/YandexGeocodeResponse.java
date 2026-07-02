package com.geocoder.strategy.yandex;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * DTO ответа Yandex Geocoder API.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class YandexGeocodeResponse {

    /** Корневой объект ответа. */
    private Response response;

    /** Обёртка ответа Yandex Geocoder. */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Response {
        @JsonProperty("GeoObjectCollection")
        private GeoObjectCollection geoObjectCollection;
    }

    /** Коллекция геообъектов. */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GeoObjectCollection {
        @JsonProperty("featureMember")
        private List<FeatureMember> featureMember;
    }

    /** Элемент коллекции геообъектов. */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FeatureMember {
        @JsonProperty("GeoObject")
        private GeoObject geoObject;
    }

    /** Геообъект с координатами. */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GeoObject {
        private Point point;
    }

    /** Точка с координатами в формате {@code "долгота широта"}. */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Point {
        private String pos;
    }
}
