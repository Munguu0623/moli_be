package com.example.moli_be.auth.service;

import com.example.moli_be.user.entity.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenService extends JwtTokenProvider {

    @Value("${application.security.jwt.refresh-token-expiration}")
    private int refreshTokenExpiration;

    public String createRefreshToken(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return createToken(userDetails.getUsername(), userDetails.getAuthorities(), refreshTokenExpiration);
    }

    public boolean validateRefreshToken(String token) {
        return validateAccessToken(token);
    }
}
