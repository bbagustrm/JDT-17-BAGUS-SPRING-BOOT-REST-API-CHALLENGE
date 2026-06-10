package org.indivaragroup.jdt17.spring.restapi.challenge.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ErrorResponse(
        @JsonProperty("message")
        String message
) {}