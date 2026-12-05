package com.shree.client;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/**
 * Passes the identity headers the API gateway added to the incoming request
 * (X-User-Id, X-User-Email, X-User-Roles) on to seat-service and fare-service.
 *
 * Why: those services trust the gateway's headers, and their "generate seat map"
 * and "save fare" endpoints require ROLE_AIRLINE_OWNER or ROLE_SYSTEM_ADMIN. The
 * person who created the flight already had one of those roles, so forwarding
 * their identity does not give anyone extra rights - it only lets the automatic
 * setup act on their behalf.
 *
 * Deliberately NOT annotated with @Configuration: it is referenced only by the
 * two clients above, so it does not become a global Feign setting.
 */
public class ForwardIdentityFeignConfig {

    private static final List<String> HEADERS = List.of("X-User-Id", "X-User-Email", "X-User-Roles");

    @Bean
    public RequestInterceptor forwardIdentityHeaders() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                HttpServletRequest request = attrs.getRequest();
                for (String header : HEADERS) {
                    String value = request.getHeader(header);
                    if (value != null && !value.isBlank()) {
                        template.header(header, value);
                    }
                }
            }
        };
    }
}
