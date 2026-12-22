package com.microservicio.bdo.errorhandler;

import com.microservicio.bdo.dto.response.ErrorResponse;
import com.microservicio.bdo.errorhandler.exceptions.MyBusinessException;
import com.microservicio.bdo.errorhandler.exceptions.NoDataFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /*
     * HTTP STATUS 409
     */
    @ExceptionHandler(MyBusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(MyBusinessException ex, HttpServletRequest request) {
        log.warn("Regla de negocio incumplida en {}: {}", request.getRequestURI(), ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(
                        HttpStatus.CONFLICT,
                        "Business rule violation",
                        ex.getMessage(),
                        request.getRequestURI()
                ));
    }

    /*
     * HTTP STATUS 404
     */
    @ExceptionHandler(NoDataFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoDataFoundException(NoDataFoundException ex, HttpServletRequest request) {

        log.warn("Recurso no encontrado en {}: {}", request.getRequestURI(), ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(
                        HttpStatus.NOT_FOUND,
                        "Resource not found",
                        ex.getMessage(),
                        request.getRequestURI()
                ));
    }

    /*
     * HTTP STATUS 400 - Bad Request (fallos de @Valid en el DTO)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {

        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        log.warn("Error de validación en {}: {}", request.getRequestURI(), message);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "Validation error",
                        message,
                        request.getRequestURI()
                ));
    }

    /*
     * HTTP STATUS 400 - Bad Request (JSON mal formado)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {

        log.warn("Cuerpo de petición inválido en {}: {}", request.getRequestURI(), ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "Malformed JSON request",
                        "El cuerpo de la petición no es válido",
                        request.getRequestURI()
                ));
    }

    /*
     * HTTP STATUS 400 - Bad Request (parámetro de URL o query con tipo/enum inválido)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        String message = "El parámetro '" + ex.getName() + "' tiene un valor inválido: " + ex.getValue();
        log.warn("Tipo de parámetro inválido en {}: {}", request.getRequestURI(), message);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "Invalid parameter",
                        message,
                        request.getRequestURI()
                ));
    }

    /*
     * HTTP STATUS 400 - Bad Request (argumentos inválidos en lógica de negocio)
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {

        log.warn("Argumento inválido en {}: {}", request.getRequestURI(), ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "Invalid argument",
                        ex.getMessage(),
                        request.getRequestURI()
                ));
    }

    /*
     * HTTP STATUS 500 - Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {

        log.error("Error inesperado en {}", request.getRequestURI(), ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Internal server error",
                        "Unexpected error occurred",
                        request.getRequestURI()
                ));
    }
}
