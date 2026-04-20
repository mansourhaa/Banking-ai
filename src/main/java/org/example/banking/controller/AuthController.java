package org.example.banking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.banking.dto.request.LoginRequest;
import org.example.banking.dto.request.RegisterRequest;
import org.example.banking.dto.response.ApiResponse;
import org.example.banking.dto.response.AuthResponse;
import org.example.banking.model.User;
import org.example.banking.dao.repository.UserRepository;
import org.example.banking.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService    authService;
    private final UserRepository userRepository;

    // ── Existing endpoints (unchanged) ────────────────────────

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        authService.register(request), "Registered!"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                authService.login(request), "Login successful!"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.success(
                authService.refreshToken(body.get("refreshToken")),
                "Token refreshed!"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(
            @RequestBody Map<String, String> body) {
        authService.logout(body.get("email"));
        return ResponseEntity.ok(ApiResponse.success(
                "Logged out successfully"));
    }

    // ── NEW: Keycloak /me endpoint ─────────────────────────────
    // Principal.getName() = email (set by JwtAuthenticationFilter)

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser(
            Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Not authenticated"));
        }

        String email = principal.getName();

        // Find user in DB or create on first Keycloak login
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setNom(email.split("@")[0]);
            newUser.setRole("CLIENT");
            newUser.setLangue("FR");
            newUser.setVille("");
            newUser.setPassword("KEYCLOAK_USER");
            return userRepository.save(newUser);
        });

        // Block banned users
        if ("BANNED".equals(user.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Account is banned"));
        }

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "id",     user.getId(),
                        "email",  user.getEmail(),
                        "nom",    user.getNom(),
                        "role",   user.getRole(),
                        "langue", user.getLangue()
                ),
                "User profile retrieved!"
        ));
    }
}