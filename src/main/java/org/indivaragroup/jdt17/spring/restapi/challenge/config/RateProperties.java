package org.indivaragroup.jdt17.spring.restapi.challenge.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class RateProperties {

    private String name;
    private String message;
    private Map<String, BigDecimal> rates;
}