package com.geocoder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO входящего REST-запроса с адресом.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressRequest {

    /** Текстовый адрес для геокодирования. */
    @NotBlank(message = "Адрес не должен быть пустым")
    private String address;
}
