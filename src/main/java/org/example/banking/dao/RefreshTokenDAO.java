package org.example.banking.dao;

import org.example.banking.model.RefreshToken;
import java.util.Optional;

public interface RefreshTokenDAO {
    Optional<RefreshToken> findByToken(String token);
    RefreshToken           save(RefreshToken refreshToken);
    void                   deleteByEmail(String email); // ✅ email
}