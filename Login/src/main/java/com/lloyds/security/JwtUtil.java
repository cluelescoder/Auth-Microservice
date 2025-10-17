package com.lloyds.security;

import com.lloyds.exception.ExpiredTokenException;
import com.lloyds.service.RedisService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    @Autowired
    private RedisService redisService;

    SecretKey getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(int customerId) {
        String token = Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(String.valueOf(customerId))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 30 * 60 * 1000))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
        logger.info("Generated token for customerId: {}", customerId);
        return token;
    }

    public String extractJti(String token) {
        String jti = extractAllClaims(token).getId();
        logger.debug("Extracted JTI from token: {}", jti);
        return jti;
    }

    public String extractId(String token) {
        String customerId = extractAllClaims(token).getSubject();
        logger.debug("Extracted customerId from token: {}", customerId);
        return customerId;
    }



    public Claims extractAllClaims(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            logger.debug("Extracted claims from token");
            return claims;
        } catch (ExpiredJwtException e) {
            logger.warn("Token is expired: {}", e.getMessage());
            throw new ExpiredTokenException("Token is expired");
        }catch (Exception e) {
            String errorMessage = "Failed to extract claims due to invalid token: " + e.getMessage();
            logger.error(errorMessage, e);
            throw new IllegalArgumentException(errorMessage, e);
        }
    }

    public void blacklistToken(String jti, String customerId) {
        redisService.blacklistToken(jti, customerId);
        logger.info("Token with JTI {} for customerId {} has been blacklisted", jti, customerId);
    }
}
