package org.example.banking.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;

@Service
public class KeycloakUserService {

    public String getCurrentUserEmail() {
        return getJwt().getClaim("email");
    }

    public String getCurrentUserKeycloakId() {
        return getJwt().getSubject();
    }

    public String getCurrentUserRole() {
        Jwt jwt = getJwt();

        // Try Keycloak realm_access first
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null) {
            Collection<String> roles = (Collection<String>) realmAccess.get("roles");
            if (roles != null) {
                if (roles.contains("ADMIN"))  return "ADMIN";
                if (roles.contains("BANNED")) return "BANNED";
                if (roles.contains("CLIENT")) return "CLIENT";
            }
        }

        // Fallback: your own JWT role claim
        String role = jwt.getClaim("role");
        if (role != null) return role;

        return "CLIENT";
    }

    private Jwt getJwt() {
        return (Jwt) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }
}