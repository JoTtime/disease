package com.example.disease.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        try {
            String jwt = getJwtFromRequest(request);

            // Add debug logging
            log.debug("=== JWT Authentication Filter ===");
            log.debug("Request URI: {}", request.getRequestURI());
            log.debug("Request Method: {}", request.getMethod());

            if (jwt != null) {
                log.debug("JWT token found, length: {}", jwt.length());

                if (validateToken(jwt)) {
                    Claims claims = getClaims(jwt);

                    // Debug: Log important claims
                    log.debug("JWT Subject (username): {}", claims.getSubject());
                    log.debug("All JWT Claims:");
                    claims.forEach((key, value) ->
                            log.debug("  {} = {}", key, value));

                    String username = claims.getSubject();
                    Long cooperativeId = claims.get("cooperativeId", Long.class);

                    // Check for roles in different possible claim names
                    List<String> roles = null;

                    // Try "roles" claim first
                    if (claims.get("roles") instanceof List) {
                        roles = claims.get("roles", List.class);
                        log.debug("Found roles in 'roles' claim: {}", roles);
                    }
                    // Try "authorities" claim
                    else if (claims.get("authorities") instanceof List) {
                        roles = claims.get("authorities", List.class);
                        log.debug("Found roles in 'authorities' claim: {}", roles);
                    }
                    // Try "scope" claim
                    else if (claims.get("scope") instanceof String) {
                        String scope = claims.get("scope", String.class);
                        roles = List.of(scope.split(" "));
                        log.debug("Found roles in 'scope' claim: {}", roles);
                    }
                    // Try "role" claim (singular)
                    else if (claims.get("role") != null) {
                        String role = claims.get("role", String.class);
                        roles = List.of(role);
                        log.debug("Found role in 'role' claim: {}", roles);
                    }

                    if (cooperativeId == null) {
                        log.warn("No cooperativeId found in JWT token!");
                        // Try alternative names
                        Integer coopIdInt = claims.get("coopId", Integer.class);
                        if (coopIdInt != null) {
                            cooperativeId = coopIdInt.longValue();
                            log.debug("Found cooperativeId as 'coopId': {}", cooperativeId);
                        }
                    }

                    // Create authorities list
                    List<SimpleGrantedAuthority> authorities;
                    if (roles != null && !roles.isEmpty()) {
                        authorities = roles.stream()
                                .map(role -> {
                                    // Ensure role has ROLE_ prefix if not present
                                    if (!role.startsWith("ROLE_")) {
                                        return new SimpleGrantedAuthority("ROLE_" + role.toUpperCase());
                                    }
                                    return new SimpleGrantedAuthority(role.toUpperCase());
                                })
                                .collect(Collectors.toList());
                        log.debug("Created authorities: {}", authorities);
                    } else {
                        authorities = List.of();
                        log.warn("No roles/authorities found in JWT token!");
                    }

                    // Create authentication
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(username, null, authorities);

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    // Add cooperativeId to request attributes
                    if (cooperativeId != null) {
                        request.setAttribute("cooperativeId", cooperativeId);
                        log.debug("Set cooperativeId in request: {}", cooperativeId);
                    } else {
                        log.error("cooperativeId is null - setting default value 1 for debugging");
                        request.setAttribute("cooperativeId", 1L); // Temporary for debugging
                    }

                    log.info("Successfully authenticated user: {} with roles: {}", username, authorities);

                } else {
                    log.error("JWT token validation failed");
                }
            } else {
                log.debug("No JWT token found in request");
            }

        } catch (Exception ex) {
            log.error("Authentication error for URI {}: {}",
                    request.getRequestURI(), ex.getMessage(), ex);

            // For debugging, don't fail immediately
            // response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            // response.getWriter().write("Authentication failed: " + ex.getMessage());
            // return;
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            log.debug("Extracted JWT token (first 30 chars): {}",
                    token.length() > 30 ? token.substring(0, 30) + "..." : token);
            return token;
        }

        // Also check other headers that might contain the token
        String authHeader = request.getHeader("X-Auth-Token");
        if (authHeader != null && !authHeader.isEmpty()) {
            log.debug("Found token in X-Auth-Token header");
            return authHeader;
        }

        return null;
    }

    private boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)))
                    .build()
                    .parseClaimsJws(token);
            log.debug("Token validation successful");
            return true;
        } catch (Exception e) {
            log.error("JWT validation failed: {}", e.getMessage());
            return false;
        }
    }

    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        // Skip filtering for certain paths (public endpoints)
        String path = request.getServletPath();
        return path.startsWith("/api/cooperative/disease-reports/files/") ||
                path.startsWith("/actuator/") ||
                path.startsWith("/api/auth/") ||
                path.startsWith("/api/public/");
    }
}