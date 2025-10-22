package com.example.moli_be.auth.service;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.moli_be.domain.entity.User;
import com.example.moli_be.user.entity.CustomUserDetails;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtTokenProvider {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;  // Base64 encoded key (recommended length >= 256 bits)

    @Value("${application.security.jwt.expiration}")
    private long accessTokenExpiration; // milliseconds

    //  Generate AccessToken from Authentication
    public String generateAccessToken(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return createToken(userDetails.getUsername(), userDetails.getAuthorities(), accessTokenExpiration);
    }

    //  Generate AccessToken from User entity
    public String generateAccessToken(User user) {
        CustomUserDetails userDetails = new CustomUserDetails(user);
        if (!userDetails.isAccountNonLocked()) {
            throw new LockedException(user.getUsername());
        }
        return createToken(userDetails.getUsername(), userDetails.getAuthorities(), accessTokenExpiration);
    }

    //  Create JWT
    public String createToken(String username, Object authorities, long expiration) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setSubject(username) // subject
                .claim("authorities", authorities) // custom claim
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    //  Extract username (subject)
    public String getUsername(String token) {
        return parseClaims(token).getSubject();
    }

    //  Validate token
    public boolean validateAccessToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getLocalizedMessage());
        } catch (ExpiredJwtException e) {
            log.error("Expired JWT token: {}", e.getLocalizedMessage());
        } catch (UnsupportedJwtException e) {
            log.error("Unsupported JWT token: {}", e.getLocalizedMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getLocalizedMessage());
        } catch (io.jsonwebtoken.security.SignatureException e) {
            log.error("Invalid JWT signature: {}", e.getLocalizedMessage());
        }
        return false;
    }

    //  Resolve token from header
    public String resolveAccessToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    //  Helpers
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
