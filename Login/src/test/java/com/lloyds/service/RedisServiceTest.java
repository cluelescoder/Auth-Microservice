package com.lloyds.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

 class RedisServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private RedisService redisService;

    @BeforeEach
     void setUp() {
        MockitoAnnotations.openMocks(this);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
     void testBlacklistToken_RedisAvailable() {
        // Arrange
        String jti = "test-jti";
        String customerId = "123";

        // Act
        redisService.blacklistToken(jti, customerId);

        // Assert
        verify(valueOperations, times(1)).set(jti, customerId, 30L, TimeUnit.MINUTES);
    }

    @Test
     void testIsTokenBlacklisted_RedisAvailable() {
        // Arrange
        String jti = "test-jti";
        when(redisTemplate.hasKey(jti)).thenReturn(true);

        // Act
        boolean isBlacklisted = redisService.isTokenBlacklisted(jti);

        // Assert
        assertTrue(isBlacklisted, "Token should be blacklisted");
    }

    @Test
     void testIsTokenBlacklisted_RedisUnavailable() {
        // Arrange
        String jti = "test-jti";
        doThrow(new RuntimeException("Redis unavailable")).when(redisTemplate).hasKey(anyString());

        // Act
        boolean isBlacklisted = redisService.isTokenBlacklisted(jti);

        // Assert
        assertFalse(isBlacklisted, "Token should not be blacklisted when not in local cache");
    }

    @Test
     void testBlacklistMultipleTokens() {
        // Arrange
        String jti1 = "test-jti-1";
        String jti2 = "test-jti-2";
        String customerId = "123";

        // Act
        redisService.blacklistToken(jti1, customerId);
        redisService.blacklistToken(jti2, customerId);

        // Assert
        verify(valueOperations, times(1)).set(jti1, customerId,30L, TimeUnit.MINUTES);
        verify(valueOperations, times(1)).set(jti2, customerId, 30L, TimeUnit.MINUTES);
    }

    @Test
     void testTokenExpirationInLocalCache() throws InterruptedException {
        // Arrange
        String jti = "test-jti-expired";
        String customerId = "123";
        doThrow(new RuntimeException("Redis unavailable")).when(valueOperations).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));

        // Act
        redisService.blacklistToken(jti, customerId);

        // Assert
        assertFalse(redisService.isTokenBlacklisted(jti), "Token should have expired in local cache");
    }

    @Test
     void testIsTokenBlacklisted_RedisAvailable_True() {
        String jti = "testJti";

        when(redisTemplate.hasKey(jti)).thenReturn(true);
        assertTrue(redisService.isTokenBlacklisted(jti), "Token should be blacklisted when Redis returns true");
    }

    @Test
     void testIsTokenBlacklisted_RedisAvailable_False() {
        String jti = "testJti";

        when(redisTemplate.hasKey(jti)).thenReturn(false);
        assertFalse(redisService.isTokenBlacklisted(jti), "Token should not be blacklisted when Redis returns false");
    }

    @Test
     void testIsTokenBlacklisted_RedisReturnsNull() {
        String jti = "testJti";
        when(redisTemplate.hasKey(jti)).thenReturn(null);
        assertFalse(redisService.isTokenBlacklisted(jti), "Token should not be blacklisted when Redis returns null");
    }

    @Test
     void testIsTokenBlacklisted_RedisUnavailable_LocalCacheHit() throws Exception {
        String jti = "testJti";

        when(redisTemplate.hasKey(jti)).thenThrow(new RuntimeException("Redis unavailable"));

        Field field = RedisService.class.getDeclaredField("localCache");
        field.setAccessible(true);
        Map<String, Long> localCache = (Map<String, Long>) field.get(redisService);
        localCache.put(jti, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5)); // Valid for 5 minutes

        assertTrue(redisService.isTokenBlacklisted(jti), "Token should be blacklisted in local cache");
    }

    @Test
     void testIsTokenBlacklisted_RedisUnavailable_LocalCacheMiss() throws Exception {
        String jti = "testJti";

        when(redisTemplate.hasKey(jti)).thenThrow(new RuntimeException("Redis unavailable"));

        Field field = RedisService.class.getDeclaredField("localCache");
        field.setAccessible(true);
        Map<String, Long> localCache = (Map<String, Long>) field.get(redisService);
        localCache.remove(jti);

        assertFalse(redisService.isTokenBlacklisted(jti), "Token should not be blacklisted in local cache if not present");
    }

    @Test
     void testIsTokenBlacklisted_TokenExpired() throws Exception {
        String jti = "testJti";

        when(redisTemplate.hasKey(jti)).thenThrow(new RuntimeException("Redis unavailable"));

        Field field = RedisService.class.getDeclaredField("localCache");
        field.setAccessible(true);
        Map<String, Long> localCache = (Map<String, Long>) field.get(redisService);
        localCache.put(jti, System.currentTimeMillis() + 1000); // 1 second expiration


        assertTrue(redisService.isTokenBlacklisted(jti), "Token should have expired from local cache");
    }

    @Test
    void testIsTokenBlacklisted_LocalCache_ExpiredToken() throws Exception {
       // Arrange
       String jti = "expired-test-jti";

       when(redisTemplate.hasKey(jti)).thenThrow(new RuntimeException("Redis unavailable"));

       // Insert token with past expiry time
       Field field = RedisService.class.getDeclaredField("localCache");
       field.setAccessible(true);
       Map<String, Long> localCache = (Map<String, Long>) field.get(redisService);
       localCache.put(jti, System.currentTimeMillis() - 1000); // Expired 1 second ago

       // Act
       boolean result = redisService.isTokenBlacklisted(jti);

       // Assert
       assertFalse(result, "Expired token should not be blacklisted in local cache");
    }



 }
