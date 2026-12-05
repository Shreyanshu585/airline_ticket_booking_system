package com.shree.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "skybook.fare")
@Getter
@Setter
public class FareProperties {
    private BigDecimal taxRatePercent = BigDecimal.valueOf(12);
}
