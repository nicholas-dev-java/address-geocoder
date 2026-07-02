package com.geocoder.strategy.dadata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * DTO ответа Dadata Suggest API.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DadataSuggestResponse {

    /** Список подсказок по адресу. */
    private List<Suggestion> suggestions;

    /** Одна подсказка с данными адреса. */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Suggestion {
        private AddressData data;
    }

    /** Данные адреса с координатами. */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AddressData {
        @JsonProperty("geo_lat")
        private String geoLat;

        @JsonProperty("geo_lon")
        private String geoLon;
    }
}
