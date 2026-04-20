package org.example.banking.dao.impl;

import lombok.RequiredArgsConstructor;
import org.example.banking.dao.RefreshTokenDAO;
import org.example.banking.model.RefreshToken;
import org.example.banking.dao.repository.RefreshTokenRepository;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenDaoImpl implements RefreshTokenDAO {

    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public void deleteByEmail(String email) {
        refreshTokenRepository.deleteByEmail(email);
    }
}