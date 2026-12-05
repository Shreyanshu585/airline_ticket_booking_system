package com.shree.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * This service has no JWT of its own to validate - the gateway already did
 * that, and forwards the result as plain headers (X-User-Id, X-User-Email,
 * X-User-Roles; see JwtAuthenticationFilter in api-gateway). This filter's
 * only job is to turn those headers into a Spring Security Authentication
 * so @PreAuthorize can use it.
 *
 * Deliberately permissive when the headers are absent, rather than
 * rejecting the request: internal service-to-service calls (Feign clients,
 * e.g. AirlineCoreServiceClient, FlightServiceClient) go straight to this
 * service via Eureka and never pass through the gateway, so they carry
 * none of these headers. None of those internal calls hit an endpoint
 * that requires a specific authority here (verified against every
 * @FeignClient in this codebase before adding any @PreAuthorize), so
 * leaving the request unauthenticated in that case is correct: it simply
 * won't satisfy a hasAuthority(...) check if one somehow applied, and
 * every endpoint without one stays reachable exactly as before.
 *
 * This is not a substitute for the gateway boundary - see PATCH_NOTES for
 * the broader note that these services must never be reachable except
 * through it.
 */
public class HeaderAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {
        String userId = request.getHeader("X-User-Id");
        String rolesHeader = request.getHeader("X-User-Roles");

        if (userId != null && !userId.isBlank()) {
            List<GrantedAuthority> authorities = (rolesHeader == null || rolesHeader.isBlank())
                    ? List.of()
                    : Arrays.stream(rolesHeader.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

            var authentication = new UsernamePasswordAuthenticationToken(userId, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
