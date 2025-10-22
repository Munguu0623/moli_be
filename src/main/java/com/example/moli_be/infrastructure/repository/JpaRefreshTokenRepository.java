package com.example.moli_be.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.moli_be.domain.entity.RefreshToken;
import com.example.moli_be.domain.ports.RefreshTokenRepository;

@Repository
public interface JpaRefreshTokenRepository extends JpaRepository<RefreshToken, UUID>, RefreshTokenRepository {
    
    @Override
    Optional<RefreshToken> findByJti(String jti);
    
    @Override
    List<RefreshToken> findByUserId(UUID userId);
    
    @Override
    @Query("SELECT r FROM RefreshToken r WHERE r.userId = :userId AND r.revokedAt IS NULL AND r.expiresAt > CURRENT_TIMESTAMP")
    List<RefreshToken> findValidTokensByUserId(UUID userId);
    
    @Override
    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.userId = :userId")
    void deleteByUserId(UUID userId);
    
    @Override
    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.expiresAt < CURRENT_TIMESTAMP")
    void deleteExpiredTokens();
}
