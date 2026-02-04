package com.backendapi.stocktradeapp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * JWT Utility Component
 * Handles JWT token generation, validation, and claims extraction
 * Implements JWT best practices including:
 * - Secure key generation and management
 * - Token expiration and refresh token support
 * - Role-based claims
 * - Comprehensive error handling
 */
@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret-key:your-secret-key-change-in-production-should-be-at-least-32-characters}")
    private String secretKey;

    @Value("${jwt.expiration:3600000}")
    private long jwtExpiration;

    @Value("${jwt.refresh-expiration:86400000}")
    private long refreshTokenExpiration;

    /**
     * Generate JWT token from UserDetails
     * 
     * @param userDetails the user details
     * @return JWT token string
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        
        // Add roles/authorities as claims (JWT best practice)
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        claims.put("roles", roles);
        
        return createToken(claims, userDetails.getUsername(), jwtExpiration);
    }

    /**
     * Generate refresh token
     * 
     * @param username the username
     * @return refresh token string
     */
    public String generateRefreshToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        return createToken(claims, username, refreshTokenExpiration);
    }

    /**
     * Create token with custom claims and expiration
     * 
     * @param claims additional claims
     * @param subject the subject (username)
     * @param expiration expiration time in milliseconds
     * @return token string
     */
    private String createToken(Map<String, Object> claims, String subject, long expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        JwtBuilder builder = Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey());

        return builder.compact();
    }

    /**
     * Extract username from token
     * 
     * @param token the JWT token
     * @return the username (subject)
     */
    public String extractUsername(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getSubject();
        } catch (ExpiredJwtException e) {
            log.warn("Token expired for user: {}", e.getClaims().getSubject());
            throw e;
        } catch (JwtException e) {
            log.warn("Invalid token: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Extract roles from token
     * 
     * @param token the JWT token
     * @return list of roles
     */
    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        try {
            Claims claims = extractAllClaims(token);
            List<String> roles = (List<String>) claims.get("roles", List.class);
            return roles != null ? roles : Collections.emptyList();
        } catch (JwtException e) {
            log.warn("Failed to extract roles from token: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Validate token and check expiration
     * 
     * @param token the JWT token
     * @return true if token is valid and not expired
     */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            log.warn("Token has expired: {}", e.getMessage());
            return false;
        } catch (JwtException e) {
            log.warn("Invalid token: {}", e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            log.warn("JWT claims string is empty: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Validate token for specific user
     * 
     * @param token the JWT token
     * @param userDetails the user details to validate against
     * @return true if token is valid for this user
     */
    public boolean isTokenValidForUser(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return (username.equals(userDetails.getUsername()) && isTokenValid(token));
        } catch (JwtException e) {
            log.warn("Token validation failed for user: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Check if token is expired
     * 
     * @param token the JWT token
     * @return true if token is expired
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException e) {
            log.warn("Failed to check expiration: {}", e.getMessage());
            return true;
        }
    }

    /**
     * Extract all claims from token
     * 
     * @param token the JWT token
     * @return the claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Get signing key from secret
     * Best practice: Use a strong, securely stored secret key
     * 
     * @return the signing key
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Get token expiration time
     * 
     * @return expiration in milliseconds
     */
    public long getTokenExpiration() {
        return jwtExpiration;
    }

    /**
     * Get refresh token expiration time
     * 
     * @return expiration in milliseconds
     */
    public long getRefreshTokenExpiration() {
        return refreshTokenExpiration;
    }
}
