package com.shree.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secret;

    private List<String> publicPaths = List.of();

    // Paths that exist only for direct, Eureka-resolved service-to-service
    // calls (Feign clients bypass the gateway entirely, so these never
    // need to be reachable through it). Without this list, any route
    // predicate that matches a whole service prefix - e.g. Path=/api/bookings/**
    // or Path=/api/payments/** - also matches its own internal-only
    // sub-paths, so any authenticated caller could hit them directly.
    private List<String> blockedPaths = List.of();

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public List<String> getPublicPaths() {
        return publicPaths;
    }

    public void setPublicPaths(List<String> publicPaths) {
        this.publicPaths = publicPaths;
    }

    public List<String> getBlockedPaths() {
        return blockedPaths;
    }

    public void setBlockedPaths(List<String> blockedPaths) {
        this.blockedPaths = blockedPaths;
    }
}