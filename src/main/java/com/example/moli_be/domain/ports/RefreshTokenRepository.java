package com.example.moli_be.domain.ports;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.moli_be.domain.entity.RefreshToken;

public interface RefreshTokenRepository {
    
    RefreshToken save(RefreshToken refreshToken);
    
    Optional<RefreshToken> findByJti(String jti);
    
    List<RefreshToken> findByUserId(UUID userId);
    
    List<RefreshToken> findValidTokensByUserId(UUID userId);
    
    void deleteById(UUID id);
    
    void deleteByUserId(UUID userId);
    
    void deleteExpiredTokens();
}
