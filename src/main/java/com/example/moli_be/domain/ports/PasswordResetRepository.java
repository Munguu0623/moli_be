package com.example.moli_be.domain.ports;

import java.util.Optional;
import java.util.UUID;

import com.example.moli_be.domain.entity.PasswordReset;

public interface PasswordResetRepository {
    
    PasswordReset save(PasswordReset passwordReset);
    
    Optional<PasswordReset> findByResetToken(String resetToken);
    
    Optional<PasswordReset> findByUserId(UUID userId);
    
    void deleteById(UUID id);
    
    void deleteByUserId(UUID userId);
    
    void deleteExpiredResets();
}
