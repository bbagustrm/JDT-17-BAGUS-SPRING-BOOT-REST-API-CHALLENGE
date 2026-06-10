package org.indivaragroup.jdt17.spring.restapi.challenge.converter;

import org.indivaragroup.jdt17.spring.restapi.challenge.config.RateProperties;
import org.indivaragroup.jdt17.spring.restapi.challenge.exception.UnsupportedCurrencyPairException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Component
@RequiredArgsConstructor
public class CurrencyConverter {

    private final RateProperties rateProperties;

    /**
     * Melakukan konversi mata uang berdasarkan rate dari konfigurasi.
     *
     * @param amount jumlah yang akan dikonversi
     * @param from   kode mata uang asal  (contoh: "USD")
     * @param to     kode mata uang tujuan (contoh: "IDR")
     * @return hasil konversi dengan presisi 2 desimal
     * @throws UnsupportedCurrencyPairException jika pasangan mata uang tidak ditemukan di config
     */
    public BigDecimal convert(BigDecimal amount, String from, String to) {
        String key = buildKey(from, to);

        log.debug("Looking up rate for key: {}", key);

        BigDecimal rate = rateProperties.getRates().get(key);

        if (rate == null) {
            log.warn("Unsupported currency pair: {}", key);
            throw new UnsupportedCurrencyPairException(
                    "Unsupported currency pair: " + from + " to " + to
            );
        }

        BigDecimal result = amount.multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);

        log.debug("Converted {} {} to {} {} (rate: {})", amount, from, result, to, rate);

        return result;
    }

    /**
     * Mengambil rate berdasarkan pasangan mata uang.
     * Dipakai oleh service untuk menyertakan rate di response.
     *
     * @param from kode mata uang asal
     * @param to   kode mata uang tujuan
     * @return rate konversi
     * @throws UnsupportedCurrencyPairException jika pasangan tidak ditemukan
     */
    public BigDecimal getRate(String from, String to) {
        String key = buildKey(from, to);
        BigDecimal rate = rateProperties.getRates().get(key);

        if (rate == null) {
            throw new UnsupportedCurrencyPairException(
                    "Unsupported currency pair: " + from + " to " + to
            );
        }

        return rate;
    }

    /**
     * Membangun composite key dari pasangan mata uang.
     * Selalu uppercase agar konsisten dengan key di application.yml.
     *
     * @param from kode mata uang asal
     * @param to   kode mata uang tujuan
     * @return composite key, contoh: "USD_IDR"
     */
    private String buildKey(String from, String to) {
        return from.toUpperCase() + "_" + to.toUpperCase();
    }
}