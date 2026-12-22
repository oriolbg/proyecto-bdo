package com.microservicio.bdo.errorhandler;

import com.microservicio.bdo.dto.response.ErrorResponse;
import com.microservicio.bdo.errorhandler.exceptions.MyBusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /*
     * HTTP STATUS 409
     */
    @ExceptionHandler(MyBusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(MyBusinessException ex, HttpServletRequest request) {
        log.warn("Rule MyBusinessException violation detected");

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(
                        HttpStatus.CONFLICT,
                        "Business rule violation",
                        ex.getMessage(),
                        request.getRequestURI()
                ));
    }
}
