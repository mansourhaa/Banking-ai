package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.banking.dto.request.LoginRequest;
import org.example.banking.dto.request.RegisterRequest;
import org.example.banking.dto.response.AuthResponse;
import org.example.banking.model.RefreshToken;
import org.example.banking.model.User;
import org.example.banking.dao.repository.UserRepository;
import org.example.banking.security.jwt.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtService            jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService    userDetailsService;
    private final RefreshTokenService   refreshTokenService;
    private final AuditLogService       auditLogService;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        var userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        auditLogService.log(user.getId(), user.getEmail(),
                "LOGIN", "Login successful", null, "SUCCESS");

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken.getToken())
                .userId(user.getId())
                .email(user.getEmail())
                .nom(user.getNom())
                .langue(user.getLangue())
                .role(user.getRole())
                .message("Login successful")
                .build();
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail()))
            throw new RuntimeException("Email already registered");

        User user = User.builder()
                .nom(request.getNom())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .langue(request.getLangue() != null ? request.getLangue() : "FR")
                .role("CLIENT")
                .build();

        User saved = userRepository.save(user);
        var userDetails = userDetailsService.loadUserByUsername(saved.getEmail());
        String token = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(saved);

        auditLogService.log(saved.getId(), saved.getEmail(),
                "REGISTER", "New account created", null, "SUCCESS");

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken.getToken())
                .userId(saved.getId())
                .email(saved.getEmail())
                .nom(saved.getNom())
                .langue(saved.getLangue())
                .role(saved.getRole())
                .message("Registration successful")
                .build();
    }

    public AuthResponse refreshToken(String refreshTokenStr) {
        RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));
        refreshTokenService.verifyExpiration(refreshToken);
        var userDetails = userDetailsService.loadUserByUsername(refreshToken.getEmail());
        String newAccessToken = jwtService.generateToken(userDetails);
        return AuthResponse.builder()
                .token(newAccessToken)
                .refreshToken(refreshTokenStr)
                .build();
    }

    public void logout(String email) {
        refreshTokenService.revokeByEmail(email);
        userRepository.findByEmail(email).ifPresent(u ->
                auditLogService.log(u.getId(), email, "LOGOUT", "Logout", null, "SUCCESS"));
    }
}