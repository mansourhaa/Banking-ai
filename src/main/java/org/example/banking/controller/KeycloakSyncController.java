package org.example.banking.controller;

import lombok.RequiredArgsConstructor;
import org.example.banking.model.User;
import org.example.banking.dao.repository.UserRepository;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/admin/keycloak")
@RequiredArgsConstructor
public class KeycloakSyncController {

    private final UserRepository userRepository;

    private static final String KEYCLOAK_URL   = "http://localhost:8080";
    private static final String REALM          = "banking";
    private static final String ADMIN_USER     = "admin";
    private static final String ADMIN_PASSWORD = "admin";

    @PostMapping("/sync-users")
    public ResponseEntity<?> syncUsersToKeycloak() {
        try {
            RestTemplate rest = new RestTemplate();

            // Step 1 — Get admin token
            HttpHeaders formHeaders = new HttpHeaders();
            formHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            String body = "grant_type=password&client_id=admin-cli" +
                    "&username=" + ADMIN_USER +
                    "&password=" + ADMIN_PASSWORD;

            ResponseEntity<Map> tokenRes = rest.exchange(
                    KEYCLOAK_URL + "/realms/master/protocol/openid-connect/token",
                    HttpMethod.POST,
                    new HttpEntity<>(body, formHeaders),
                    Map.class
            );

            String adminToken = (String) tokenRes.getBody().get("access_token");

            // Step 2 — Get all users from DB
            List<User> users = userRepository.findAll();

            HttpHeaders authHeaders = new HttpHeaders();
            authHeaders.setContentType(MediaType.APPLICATION_JSON);
            authHeaders.setBearerAuth(adminToken);

            int created = 0;
            int skipped = 0;
            List<String> errors = new ArrayList<>();

            for (User user : users) {
                try {
                    // Build Keycloak user payload
                    Map<String, Object> kcUser = new HashMap<>();
                    kcUser.put("username", user.getEmail());
                    kcUser.put("email", user.getEmail());
                    kcUser.put("firstName", user.getNom().split(" ")[0]);
                    kcUser.put("lastName", user.getNom().contains(" ")
                            ? user.getNom().substring(user.getNom().indexOf(" ") + 1) : "");
                    kcUser.put("enabled", true);
                    kcUser.put("emailVerified", true);

                    // Set password
                    Map<String, Object> credential = new HashMap<>();
                    credential.put("type", "password");
                    credential.put("value", "password123");
                    credential.put("temporary", false);
                    kcUser.put("credentials", List.of(credential));

                    // Set role via attributes
                    Map<String, List<String>> attributes = new HashMap<>();
                    attributes.put("role", List.of(user.getRole()));
                    kcUser.put("attributes", attributes);

                    ResponseEntity<Void> createRes = rest.exchange(
                            KEYCLOAK_URL + "/admin/realms/" + REALM + "/users",
                            HttpMethod.POST,
                            new HttpEntity<>(kcUser, authHeaders),
                            Void.class
                    );

                    if (createRes.getStatusCode() == HttpStatus.CREATED) {
                        // Assign realm role
                        assignRole(rest, authHeaders, adminToken,
                                user.getEmail(), user.getRole());
                        created++;
                    }
                } catch (Exception e) {
                    if (e.getMessage().contains("409")) {
                        skipped++; // already exists
                    } else {
                        errors.add(user.getEmail() + ": " + e.getMessage());
                    }
                }
            }

            return ResponseEntity.ok(Map.of(
                    "total",   users.size(),
                    "created", created,
                    "skipped", skipped,
                    "errors",  errors
            ));

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    private void assignRole(RestTemplate rest, HttpHeaders headers,
                            String adminToken, String email, String role) {
        try {
            // Get user ID by email
            ResponseEntity<List> usersRes = rest.exchange(
                    KEYCLOAK_URL + "/admin/realms/" + REALM +
                            "/users?email=" + email + "&exact=true",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    List.class
            );

            if (usersRes.getBody() == null || usersRes.getBody().isEmpty()) return;
            Map<String, Object> kcUser = (Map<String, Object>)
                    usersRes.getBody().get(0);
            String userId = (String) kcUser.get("id");

            // Get role representation
            ResponseEntity<Map> roleRes = rest.exchange(
                    KEYCLOAK_URL + "/admin/realms/" + REALM +
                            "/roles/" + role.toUpperCase(),
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Map.class
            );

            Map<String, Object> roleRep = roleRes.getBody();

            // Assign role to user
            rest.exchange(
                    KEYCLOAK_URL + "/admin/realms/" + REALM +
                            "/users/" + userId + "/role-mappings/realm",
                    HttpMethod.POST,
                    new HttpEntity<>(List.of(roleRep), headers),
                    Void.class
            );
        } catch (Exception e) {
            System.err.println("Failed to assign role for " + email + ": " + e.getMessage());
        }
    }
}