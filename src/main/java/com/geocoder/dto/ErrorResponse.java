package com.geocoder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO стандартизированного ответа об ошибке.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    /** Время возникновения ошибки. */
    private LocalDateTime timestamp;

    /** HTTP-статус. */
    private int status;

    /** Краткое описание типа ошибки. */
    private String error;

    /** Подробное сообщение об ошибке. */
    private String message;

    /** Путь запроса, вызвавшего ошибку. */
    private String path;
}
