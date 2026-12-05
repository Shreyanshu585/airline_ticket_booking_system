package com.shree.security;

import com.shree.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.PathMatcher;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Validates the Authorization header on every request that isn't listed
 * under jwt.public-paths, then forwards the caller's identity downstream
 * as plain headers (X-User-Id, X-User-Email, X-User-Roles) - this is what
 * lets airline-core-service's @RequestHeader("X-User-Id") (and every new
 * service that follows the same pattern) trust the gateway instead of
 * each one re-implementing JWT parsing.
 *
 * Uses the same HMAC secret and claim names user-service's JwtProvider
 * signs with ("email", "authorities") plus the subject (user id) that was
 * just added there - see the project notes on that fix.
 */
@Component

public class JwtAuthenticationFilter implements WebFilter, Ordered {

    private final JwtProperties jwtProperties;
    private final PathMatcher pathMatcher;

    public JwtAuthenticationFilter(JwtProperties jwtProperties, PathMatcher pathMatcher) {
        this.jwtProperties = jwtProperties;
        this.pathMatcher = pathMatcher;
    }
    @Override
    public int getOrder() {
        return -100;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Checked first, ahead of the JWT check: a valid token must never
        // be enough to reach an internal-only endpoint from outside the
        // cluster - these have no business logic that trusts the caller's
        // identity beyond "this was booking-service's own Feign client".
        if (isBlockedPath(path)) {
            return forbidden(exchange, "This endpoint is for internal service-to-service use only.");
        }

        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        List<String> authHeaders = request.getHeaders().get("Authorization");
        if (authHeaders == null || authHeaders.isEmpty() || !authHeaders.get(0).startsWith("Bearer ")) {
            return unauthorized(exchange, "Missing or malformed Authorization header");
        }

        String token = authHeaders.get(0).substring(7);

        try {
            Claims claims = parseClaims(token);

            String userId = claims.getSubject();
            String email = claims.get("email", String.class);
            String roles = claims.get("authorities", String.class);

            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Id", userId == null ? "" : userId)
                    .header("X-User-Email", email == null ? "" : email)
                    .header("X-User-Roles", roles == null ? "" : roles)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (ExpiredJwtException ex) {
            return unauthorized(exchange, "Token has expired");
        } catch (JwtException | IllegalArgumentException ex) {
            return unauthorized(exchange, "Invalid token");
        }
    }

    private Claims parseClaims(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private boolean isPublicPath(String path) {
        return jwtProperties.getPublicPaths().stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private boolean isBlockedPath(String path) {
        return jwtProperties.getBlockedPaths().stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        return respond(exchange, HttpStatus.UNAUTHORIZED, "Unauthorized", message);
    }

    private Mono<Void> forbidden(ServerWebExchange exchange, String message) {
        return respond(exchange, HttpStatus.FORBIDDEN, "Forbidden", message);
    }

    private Mono<Void> respond(ServerWebExchange exchange, HttpStatus status, String error, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");
        String body = String.format(
                "{\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
                status.value(), error, message, exchange.getRequest().getURI().getPath());
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
    }
}
