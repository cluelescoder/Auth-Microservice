package com.lloyds.security;

import com.lloyds.service.RedisService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

 class JwtUtilTest {

    @Mock
    private RedisService redisService;

    @InjectMocks
    private JwtUtil jwtUtil;

    private SecretKey secretKey;

    @BeforeEach
     void setUp() {
        MockitoAnnotations.openMocks(this);
        String secret = Base64.getEncoder().encodeToString(Keys.secretKeyFor(SignatureAlgorithm.HS256).getEncoded());
        ReflectionTestUtils.setField(jwtUtil, "secret", secret);
        ReflectionTestUtils.setField(jwtUtil, "expiration", 1000L * 60 * 60); // 1 hour
        secretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }

    @Test
     void testGenerateToken() {
        String token = jwtUtil.generateToken(123);
        assertNotNull(token, "Generated token should not be null");
    }

    @Test
     void testExtractJti() {
        String token = Jwts.builder()
                .setId("test-jti")
                .setSubject("123")
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();

        String jti = jwtUtil.extractJti(token);
        assertEquals("test-jti", jti, "JTI should match the expected value");
    }

    @Test
     void testExtractId() {
        String token = Jwts.builder()
                .setSubject("123")
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();

        String id = jwtUtil.extractId(token);
        assertEquals("123", id, "Customer ID should match the expected value");
    }


    @Test
     void testExtractAllClaims_InvalidToken() {
        String token = "invalid-token";

        assertThrows(IllegalArgumentException.class, () -> jwtUtil.extractAllClaims(token), "Should throw IllegalArgumentException for invalid token");
    }

    @Test
     void testBlacklistToken() {
        jwtUtil.blacklistToken("test-jti", "123");
        verify(redisService, times(1)).blacklistToken("test-jti", "123");
    }




}
