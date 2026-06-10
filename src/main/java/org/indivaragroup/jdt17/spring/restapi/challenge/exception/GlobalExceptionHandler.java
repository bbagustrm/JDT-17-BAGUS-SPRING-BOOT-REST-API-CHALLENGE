package org.indivaragroup.jdt17.spring.restapi.challenge.exception;

import org.indivaragroup.jdt17.spring.restapi.challenge.dto.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Tangani validasi @RequestParam — dari @Validated di controller.
     * Contoh: amount <= 0, from/to kosong
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex) {

        // Ambil pesan pertama dari semua violation
        String message = ex.getConstraintViolations()
                .stream()
                .findFirst()
                .map(v -> v.getMessage())
                .orElse("Validation error");

        log.warn("Validation failed: {}", message);
        return ResponseEntity
                .badRequest()
                .body(new ErrorResponse(message));
    }

    /**
     * Tangani pasangan mata uang yang tidak didukung.
     * Contoh: from=JPY&to=IDR — tidak ada di config
     */
    @ExceptionHandler(UnsupportedCurrencyPairException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedPair(
            UnsupportedCurrencyPairException ex) {

        log.warn("Unsupported currency pair: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(new ErrorResponse(ex.getMessage()));
    }

    /**
     * Catch-all — untuk exception yang tidak terduga
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Internal server error"));
    }
}