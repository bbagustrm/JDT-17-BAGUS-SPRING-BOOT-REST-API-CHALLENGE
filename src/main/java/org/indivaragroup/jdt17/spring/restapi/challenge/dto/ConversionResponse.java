package org.indivaragroup.jdt17.spring.restapi.challenge.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record ConversionResponse(
        @JsonProperty("amount")
        java.math.BigDecimal amount,

        @JsonProperty("from")
        String from,

        @JsonProperty("to")
        String to,

        @JsonProperty("rate")
        java.math.BigDecimal rate,

        @JsonProperty("result")
        java.math.BigDecimal result
) {}