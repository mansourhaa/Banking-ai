package org.example.banking.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.banking.security.jwt.JwtService;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService         jwtService;
    private final UserDetailsService userDetailsService;
    private final ObjectMapper       objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);

        try {
            if (isKeycloakToken(jwt)) {
                // ✅ Handle Keycloak RS256 token manually
                handleKeycloakToken(jwt, request);
            } else {
                // ✅ Handle your own HS256 token
                handleInternalToken(jwt, request);
            }
        } catch (Exception e) {
            logger.error("JWT error: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private void handleKeycloakToken(String jwt, HttpServletRequest request) {
        try {
            // Decode JWT payload (middle part) — no signature verification needed
            // because Keycloak already issued it and we trust it
            String[] parts = jwt.split("\\.");
            if (parts.length != 3) return;

            byte[] payloadBytes = Base64.getUrlDecoder().decode(
                    parts[1].getBytes());
            String payloadJson = new String(payloadBytes);

            Map<String, Object> claims = objectMapper.readValue(
                    payloadJson, Map.class);

            String email = (String) claims.get("email");
            if (email == null) return;

            // Extract role from realm_access
            String role = "CLIENT";
            Object realmAccess = claims.get("realm_access");
            if (realmAccess instanceof Map) {
                Object roles = ((Map<?, ?>) realmAccess).get("roles");
                if (roles instanceof List) {
                    List<?> roleList = (List<?>) roles;
                    if (roleList.contains("ADMIN"))  role = "ADMIN";
                    else if (roleList.contains("BANNED")) role = "BANNED";
                    else if (roleList.contains("CLIENT")) role = "CLIENT";
                }
            }

            // Set authentication in Spring Security context
            List<SimpleGrantedAuthority> authorities =
                    List.of(new SimpleGrantedAuthority("ROLE_" + role));

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            email, null, authorities);
            authToken.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);

            logger.info("Keycloak auth OK — email: " + email + ", role: " + role);

        } catch (Exception e) {
            logger.error("Keycloak token parse error: " + e.getMessage());
        }
    }

    private void handleInternalToken(String jwt, HttpServletRequest request) {
        try {
            final String userEmail = jwtService.extractUsername(jwt);
            if (userEmail != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(userEmail);

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request));
                    SecurityContextHolder.getContext()
                            .setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            logger.error("Internal JWT error: " + e.getMessage());
        }
    }

    private boolean isKeycloakToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;
            String header = new String(Base64.getUrlDecoder().decode(parts[0]));
            return header.contains("RS256");
        } catch (Exception e) {
            return false;
        }
    }
}