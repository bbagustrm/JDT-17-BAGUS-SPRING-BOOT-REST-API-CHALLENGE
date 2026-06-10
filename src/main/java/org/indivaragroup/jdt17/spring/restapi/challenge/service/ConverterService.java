package org.indivaragroup.jdt17.spring.restapi.challenge.service;

import org.indivaragroup.jdt17.spring.restapi.challenge.config.RateProperties;
import org.indivaragroup.jdt17.spring.restapi.challenge.converter.CurrencyConverter;
import org.indivaragroup.jdt17.spring.restapi.challenge.dto.ConversionResponse;
import org.indivaragroup.jdt17.spring.restapi.challenge.dto.InfoResponse;
import org.indivaragroup.jdt17.spring.restapi.challenge.dto.ProfileResponse;
import org.indivaragroup.jdt17.spring.restapi.challenge.dto.RateResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConverterService {

    private final CurrencyConverter currencyConverter;
    private final RateProperties rateProperties;

    /**
     * Melakukan konversi mata uang dan membangun response.
     * Controller tidak boleh menyentuh logika ini secara langsung.
     *
     * @param amount jumlah yang dikonversi
     * @param from   kode mata uang asal
     * @param to     kode mata uang tujuan
     * @return ConversionResponse berisi amount, from, to, rate, result
     */
    public ConversionResponse convert(BigDecimal amount, String from, String to) {
        log.info("Converting {} {} to {}", amount, from, to);

        BigDecimal rate   = currencyConverter.getRate(from, to);
        BigDecimal result = currencyConverter.convert(amount, from, to);

        log.info("Conversion result: {} {} = {} {}", amount, from, result, to);

        return ConversionResponse.builder()
                .amount(amount)
                .from(from.toUpperCase())
                .to(to.toUpperCase())
                .rate(rate)
                .result(result)
                .build();
    }

    /**
     * Mengembalikan nama aplikasi dari konfigurasi.
     * Jika APP_NAME env var tidak di-set, nilai fallback dari YAML dipakai.
     *
     * @return InfoResponse berisi applicationName
     */
    public InfoResponse getAppInfo() {
        String appName = rateProperties.getName();
        log.debug("App name from config: {}", appName);
        return new InfoResponse(appName);
    }

    /**
     * Mengembalikan pesan sesuai active profile (dev/prod).
     *
     * @return ProfileResponse berisi message dari profile aktif
     */
    public ProfileResponse getProfileMessage() {
        String message = rateProperties.getMessage();
        log.debug("Profile message: {}", message);
        return new ProfileResponse(message);
    }

    /**
     * Mengembalikan semua rate yang tersedia.
     * Map "USD_IDR" → 16000 diubah menjadi list RateResponse.
     *
     * @return list of RateResponse (from, to, rate)
     */
    public List<RateResponse> getAllRates() {
        return rateProperties.getRates()
                .entrySet()
                .stream()
                .map(this::toRateResponse)
                .toList();
    }

    /**
     * Mengubah satu entry Map (key="USD_IDR", value=16000)
     * menjadi RateResponse object.
     *
     * @param entry satu entry dari Map rates
     * @return RateResponse dengan from, to, rate terisi
     */
    private RateResponse toRateResponse(Map.Entry<String, BigDecimal> entry) {
        String[] parts = entry.getKey().split("_");
        return RateResponse.builder()
                .from(parts[0])
                .to(parts[1])
                .rate(entry.getValue())
                .build();
    }
}