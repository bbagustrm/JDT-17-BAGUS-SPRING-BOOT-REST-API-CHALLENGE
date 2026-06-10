package org.indivaragroup.jdt17.spring.restapi.challenge.controller;

import org.indivaragroup.jdt17.spring.restapi.challenge.dto.*;
import org.indivaragroup.jdt17.spring.restapi.challenge.service.ConverterService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ConverterController {

    private final ConverterService converterService;

    @GetMapping("/converter")
    public ResponseEntity<ConversionResponse> convert(
            @RequestParam
            @Positive(message = "Amount must be greater than zero")
            BigDecimal amount,

            @RequestParam
            @NotBlank(message = "From currency must not be blank")
            String from,

            @RequestParam
            @NotBlank(message = "To currency must not be blank")
            String to
    ) {
        log.info("GET /api/converter — amount={}, from={}, to={}", amount, from, to);
        return ResponseEntity.ok(converterService.convert(amount, from, to));
    }

    @GetMapping("/info")
    public ResponseEntity<InfoResponse> getInfo() {
        return ResponseEntity.ok(converterService.getAppInfo());
    }

    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> getProfile() {
        return ResponseEntity.ok(converterService.getProfileMessage());
    }

    @GetMapping("/rates")
    public ResponseEntity<List<RateResponse>> getRates() {
        return ResponseEntity.ok(converterService.getAllRates());
    }
}