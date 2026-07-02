package com.geocoder.strategy.dadata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * DTO запроса к Dadata Suggest API.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DadataSuggestRequest {

    /** Поисковый запрос с адресом. */
    private String query;

    /** Максимальное количество подсказок в ответе. */
    private int count = 1;
}
