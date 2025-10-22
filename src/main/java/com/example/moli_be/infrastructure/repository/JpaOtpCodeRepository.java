package com.example.moli_be.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.moli_be.domain.entity.OtpCode;
import com.example.moli_be.domain.ports.OtpCodeRepository;

@Repository
public interface JpaOtpCodeRepository extends JpaRepository<OtpCode, UUID>, OtpCodeRepository {
    
    @Override
    Optional<OtpCode> findByDestinationAndCodeAndPurpose(String destination, String code, OtpCode.OtpPurpose purpose);
    
    @Override
    List<OtpCode> findByUserId(UUID userId);
    
    @Override
    List<OtpCode> findByDestination(String destination);
    
    @Override
    @Modifying
    @Query("DELETE FROM OtpCode o WHERE o.userId = :userId")
    void deleteByUserId(UUID userId);
    
    @Override
    @Modifying
    @Query("DELETE FROM OtpCode o WHERE o.expiresAt < CURRENT_TIMESTAMP")
    void deleteExpiredOtps();
}
