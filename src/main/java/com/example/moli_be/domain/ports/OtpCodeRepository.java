package com.example.moli_be.domain.ports;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.moli_be.domain.entity.OtpCode;

public interface OtpCodeRepository {
    
    OtpCode save(OtpCode otpCode);
    
    Optional<OtpCode> findByDestinationAndCodeAndPurpose(String destination, String code, OtpCode.OtpPurpose purpose);
    
    List<OtpCode> findByUserId(UUID userId);
    
    List<OtpCode> findByDestination(String destination);
    
    void deleteById(UUID id);
    
    void deleteByUserId(UUID userId);
    
    void deleteExpiredOtps();
}
