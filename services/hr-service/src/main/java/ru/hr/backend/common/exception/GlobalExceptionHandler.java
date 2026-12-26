package ru.hr.backend.common.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidation(
            MethodArgumentNotValidException exception
    ) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.putIfAbsent(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        exception.getBindingResult()
                .getGlobalErrors()
                .forEach(error ->
                        errors.putIfAbsent(
                                "employee",
                                error.getDefaultMessage()
                        )
                );

        return response(
                400,
                "Validation failed",
                errors
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleConstraintViolation(
            ConstraintViolationException exception
    ) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getConstraintViolations()
                .forEach(violation ->
                        errors.put(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        )
                );

        return response(
                400,
                "Validation failed",
                errors
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handleNotFound(
            ResourceNotFoundException exception
    ) {

        return response(
                404,
                "Resource not found",
                exception.getMessage()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleIllegalArgument(
            IllegalArgumentException exception
    ) {

        return response(
                400,
                "Invalid request",
                exception.getMessage()
        );
    }

    /** Ошибка соседнего сервиса: передаём причину клиенту вместо безликого 500. */
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Map<String, Object>> handleDownstream(RestClientResponseException exception) {
        LOG.error("Ошибка вызова сервиса: {}", exception.getMessage(), exception);
        int code = exception.getStatusCode().value();
        int status = code == 400 || code == 404 || code == 409 ? code : 502;
        return ResponseEntity.status(status).body(response(status, "Service error",
                "Связанный сервис вернул ошибку " + code + ": " + exception.getResponseBodyAsString()));
    }

    @ExceptionHandler(ResourceAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> handleUnavailable(ResourceAccessException exception) {
        LOG.error("Сервис недоступен", exception);
        return response(503, "Service unavailable", "Один из сервисов недоступен: " + exception.getMessage());
    }

    private Map<String, Object> response(
            int status,
            String error,
            Object details
    ) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", status);
        response.put("error", error);
        response.put("details", details);
        response.put("message", details instanceof String text ? text : String.valueOf(details));

        return response;
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleIllegalState(
            IllegalStateException exception
    ) {
        return response(
                409,
                "Conflict",
                exception.getMessage()
        );
    }
}