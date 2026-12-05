package com.shree.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Binds the external-api.aviationstack.* keys from application.yml.
 * Keeps the API key out of Java code entirely.
 */
@Component
@ConfigurationProperties(prefix = "external-api.aviationstack")
@Data
public class ExternalApiProperties {
    private String baseUrl;
    private String key;
}
