package com.TreasureHunter.AuthService.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.sql.Date;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Data
@Slf4j
public class JwtUtils {

    @Value("${jwt.private-key-path:}")
    private Resource privateKeyPath;

    @Value("${jwt.public-key-path}")
    private Resource publicKeyPath;

    @Value("${jwt.access-expiration:${jwt.expiration:PT1H}}")
    private Duration accessExpiration;

    @Value("${jwt.refresh-expiration:P7D}")
    private Duration refreshExpiration;

    private PrivateKey privateKey;
    private PublicKey publicKey;

    // Load keys once
    private void loadKeys() {
        try {
            if (publicKey == null) {
                byte[] pubBytes = publicKeyPath.getInputStream().readAllBytes();
                String pubContent = new String(pubBytes)
                        .replaceAll("-----BEGIN (.*)-----", "")
                        .replaceAll("-----END (.*)-----", "")
                        .replaceAll("\\s", "");
                X509EncodedKeySpec pubSpec = new X509EncodedKeySpec(Base64.getDecoder().decode(pubContent));
                publicKey = KeyFactory.getInstance("RSA").generatePublic(pubSpec);
            }

            if (privateKeyPath.exists() && privateKey == null) {
                byte[] privateBytes = privateKeyPath.getInputStream().readAllBytes();
                String privateContent = new String(privateBytes)
                        .replaceAll("-----BEGIN (.*)-----", "")
                        .replaceAll("-----END (.*)-----", "")
                        .replaceAll("\\s", "");
                PKCS8EncodedKeySpec privateSpec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateContent));
                privateKey = KeyFactory.getInstance("RSA").generatePrivate(privateSpec);
            }
        } catch (IOException | RuntimeException e) {
            log.error("❌ Failed to load RSA keys: {}", e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Error loading RSA keys", e);
        }
    }

    /** ✅ Generate JWT (only if private key available) */
    public String generateToken(String subject, Map<String, Object> claims) {
        return generateAccessToken(subject, claims);
    }

    /** ✅ Generate Access Token */
    public String generateAccessToken(String subject, Map<String, Object> claims) {
        return buildToken(subject, claims, accessExpiration, "access");
    }

    /** ✅ Generate Refresh Token */
    public String generateRefreshToken(String subject, Map<String, Object> claims) {
        return buildToken(subject, claims, refreshExpiration, "refresh");
    }

    /** ✅ Validate and parse JWT (use public key) */
    public Claims validateAndGetClaims(String token) {
        loadKeys();
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isRefreshToken(Claims claims) {
        return "refresh".equals(claims.get("tokenType", String.class));
    }

    private String buildToken(String subject, Map<String, Object> claims, Duration expiration, String tokenType) {
        loadKeys();
        if (privateKey == null) {
            throw new IllegalStateException("Private key not available in this service");
        }

        Instant now = Instant.now();
        Instant expiry = now.plus(expiration);

        Map<String, Object> claimsWithType = new HashMap<>(claims);
        claimsWithType.put("tokenType", tokenType);

        return Jwts.builder()
                .setSubject(subject)
                .addClaims(claimsWithType)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }
}
