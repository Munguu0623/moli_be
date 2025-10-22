package com.example.moli_be.infrastructure.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.moli_be.domain.entity.PasswordReset;
import com.example.moli_be.domain.ports.PasswordResetRepository;

@Repository
public interface JpaPasswordResetRepository extends JpaRepository<PasswordReset, UUID>, PasswordResetRepository {
    
    @Override
    Optional<PasswordReset> findByResetToken(String resetToken);
    
    @Override
    Optional<PasswordReset> findByUserId(UUID userId);
    
    @Override
    @Modifying
    @Query("DELETE FROM PasswordReset p WHERE p.userId = :userId")
    void deleteByUserId(UUID userId);
    
    @Override
    @Modifying
    @Query("DELETE FROM PasswordReset p WHERE p.expiresAt < CURRENT_TIMESTAMP")
    void deleteExpiredResets();
}
