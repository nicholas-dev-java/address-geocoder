package com.geocoder.exception;

import com.geocoder.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

/**
 * Глобальная обработка ошибок REST API.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Обрабатывает ошибки валидации входных данных.
     *
     * @param ex      исключение валидации
     * @param request текущий HTTP-запрос
     * @return ответ с кодом 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Ошибка валидации");

        return buildResponse(HttpStatus.BAD_REQUEST, "Ошибка валидации", message, request.getRequestURI());
    }

    /**
     * Обрабатывает ситуацию, когда координаты не найдены.
     *
     * @param ex      исключение
     * @param request текущий HTTP-запрос
     * @return ответ с кодом 404
     */
    @ExceptionHandler(GeocodingNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleGeocodingNotFound(
            GeocodingNotFoundException ex,
            HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "Не найдено", ex.getMessage(), request.getRequestURI());
    }

    /**
     * Обрабатывает ошибки внешних API (Yandex, Dadata).
     *
     * @param ex      исключение
     * @param request текущий HTTP-запрос
     * @return ответ с кодом 502
     */
    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ErrorResponse> handleExternalApi(
            ExternalApiException ex,
            HttpServletRequest request) {
        log.error("Ошибка внешнего API от {}: {}", ex.getProvider(), ex.getMessage(), ex);
        return buildResponse(HttpStatus.BAD_GATEWAY, "Ошибка внешнего API", ex.getMessage(), request.getRequestURI());
    }

    /**
     * Обрабатывает ошибки доступа к базе данных.
     *
     * @param ex      исключение
     * @param request текущий HTTP-запрос
     * @return ответ с кодом 500
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDatabase(
            DataAccessException ex,
            HttpServletRequest request) {
        log.error("Ошибка базы данных: {}", ex.getMessage(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка базы данных",
                "Не удалось сохранить результат геокодирования", request.getRequestURI());
    }

    /**
     * Обрабатывает непредвиденные ошибки.
     *
     * @param ex      исключение
     * @param request текущий HTTP-запрос
     * @return ответ с кодом 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(
            Exception ex,
            HttpServletRequest request) {
        log.error("Непредвиденная ошибка: {}", ex.getMessage(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера",
                "Произошла непредвиденная ошибка", request.getRequestURI());
    }

    /**
     * Формирует стандартный {@link ErrorResponse}.
     *
     * @param status  HTTP-статус
     * @param error   тип ошибки
     * @param message подробное сообщение
     * @param path    путь запроса
     * @return HTTP-ответ с телом ошибки
     */
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String error,
            String message,
            String path) {
        ErrorResponse body = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(error)
                .message(message)
                .path(path)
                .build();
        return ResponseEntity.status(status).body(body);
    }
}
