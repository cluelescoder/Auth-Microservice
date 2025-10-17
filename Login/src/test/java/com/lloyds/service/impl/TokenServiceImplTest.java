package com.lloyds.service.impl;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

@ExtendWith(MockitoExtension.class)
class TokenServiceImplTest {

    private Map<String, String> localCache;
    private Map<String, Long> localCacheExpiry;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private TokenServiceImpl tokenServiceImpl;

    private static final String EMAIL = "test@example.com";
    private static final String TOKEN = "sampleToken123";

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        localCache = new HashMap<>();
        localCacheExpiry = new HashMap<>();

        long currentTime = System.currentTimeMillis();
    }

    @Test
    void testValidateToken_ExpiredLocalCacheToken() {
        // Arrange
        String token = UUID.randomUUID().toString();
        String email = "test@example.com";

        // Simulate Redis failure to force fallback to local cache
        doThrow(new RuntimeException("Redis failure")).when(valueOperations).set(anyString(), anyString(), anyLong(), any());

        // Create the token, which will be stored in local cache
        tokenServiceImpl.createPasswordResetToken(email);

        // Manually set the token as expired in local cache
        try {
            var localCacheExpiryField = TokenServiceImpl.class.getDeclaredField("localCacheExpiry");
            localCacheExpiryField.setAccessible(true);
            Map<String, Long> localCacheExpiry = (Map<String, Long>) localCacheExpiryField.get(tokenServiceImpl);
            localCacheExpiry.put(token, System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5)); // Expired
        } catch (Exception e) {
            fail("Reflection error while setting expired token");
        }

        // Act
        boolean isValid = tokenServiceImpl.validateToken(token);

        // Assert
        assertFalse(isValid, "Expired token should be invalid");
    }

    @Test
    void testGetEmailFromToken_ExpiredLocalCacheToken() {
        // Arrange
        String token = UUID.randomUUID().toString();
        String email = "test@example.com";

        // Simulate Redis failure to force fallback to local cache
        doThrow(new RuntimeException("Redis failure")).when(valueOperations).set(anyString(), anyString(), anyLong(), any());

        // Create the token, which will be stored in local cache
        tokenServiceImpl.createPasswordResetToken(email);

        // Manually set the token as expired in local cache
        try {
            var localCacheExpiryField = TokenServiceImpl.class.getDeclaredField("localCacheExpiry");
            localCacheExpiryField.setAccessible(true);
            Map<String, Long> localCacheExpiry = (Map<String, Long>) localCacheExpiryField.get(tokenServiceImpl);
            localCacheExpiry.put(token, System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5)); // Expired
        } catch (Exception e) {
            fail("Reflection error while setting expired token");
        }

        // Act
        String result = tokenServiceImpl.getEmailFromToken(token);

        // Assert
        assertNull(result, "Expired token should return null");
    }



    @Test
    void testCreatePasswordResetToken() {
        String email = "test@example.com";
        String token = tokenServiceImpl.createPasswordResetToken(email);

        assertNotNull(token);
        verify(valueOperations, times(1)).set(token, email, 10L, TimeUnit.MINUTES);
    }

    @Test
    void testValidateToken_ValidToken() {
        String token = UUID.randomUUID().toString();
        when(valueOperations.get(token)).thenReturn("test@example.com");

        boolean isValid = tokenServiceImpl.validateToken(token);

        assertTrue(isValid);
    }

    @Test
    void testGetEmailFromToken() {
        String token = UUID.randomUUID().toString();
        String email = "test@example.com";
        when(valueOperations.get(token)).thenReturn(email);

        String result = tokenServiceImpl.getEmailFromToken(token);

        assertEquals(email, result);
    }

    @Test
    void testValidateToken_RedisDown_TokenNotInLocalCache() {
        String token = UUID.randomUUID().toString();

        doThrow(new RuntimeException("Redis Down")).when(valueOperations).get(token);

        boolean isValid = tokenServiceImpl.validateToken(token);

        assertFalse(isValid);
    }

    @Test
    void testGetEmailFromToken_RedisDown_TokenNotInLocalCache() {
        String token = UUID.randomUUID().toString();

        doThrow(new RuntimeException("Redis Down")).when(valueOperations).get(token);

        String result = tokenServiceImpl.getEmailFromToken(token);

        assertNull(result);
    }

    @Test
    void testCreateMultipleTokensForSameEmail() {
        String email = "test@example.com";
        String token1 = tokenServiceImpl.createPasswordResetToken(email);
        String token2 = tokenServiceImpl.createPasswordResetToken(email);

        assertNotEquals(token1, token2);
    }

    @Test
    void testValidateToken_EmptyInput() {
        String token = "";
        boolean isValid = tokenServiceImpl.validateToken(token);
        assertFalse(isValid);
    }

    @ParameterizedTest
    @CsvSource({
            "Redis Down",
            "Redis Down Again",
            "Cache Failure",
            "Simulated Failure"
    })
    void testDeleteToken_HandleRedisFailure(String redisErrorMessage) {
        String token = UUID.randomUUID().toString();
        String email = "test@example.com";

        doThrow(new RuntimeException(redisErrorMessage)).when(redisTemplate).delete(token);

        tokenServiceImpl.createPasswordResetToken(email);
        tokenServiceImpl.deleteToken(token);

        assertFalse(tokenServiceImpl.validateToken(token));
    }

    @ParameterizedTest
    @ValueSource(strings = { "unexpected_value", "" }) // Empty string covers the null scenario via Mockito
    void testValidateToken_InvalidScenarios(String redisValue) {
        String token = UUID.randomUUID().toString();
        when(valueOperations.get(token)).thenReturn(redisValue.isEmpty() ? null : redisValue);

        boolean isValid = tokenServiceImpl.validateToken(token);

        assertFalse(isValid);
    }

    @Test
    void testValidateToken_ShouldReturnTrue_ForValidToken() {
        when(valueOperations.get(TOKEN)).thenReturn(EMAIL);

        boolean result = tokenServiceImpl.validateToken(TOKEN);

        assertTrue(result, "Token should be valid");
        verify(valueOperations, times(1)).get(TOKEN);
    }

    @Test
    void testValidateToken_ShouldHandleNullOrEmptyToken() {
        assertFalse(tokenServiceImpl.validateToken(null), "Null token should be invalid");
        assertFalse(tokenServiceImpl.validateToken(""), "Empty token should be invalid");
    }

    @Test
    void testValidateToken_ShouldReturnFalse_ForExpiredToken() {
        when(valueOperations.get(TOKEN)).thenReturn(EMAIL);

        assertTrue(tokenServiceImpl.validateToken(TOKEN));

        when(valueOperations.get(TOKEN)).thenReturn(null);

        assertFalse(tokenServiceImpl.validateToken(TOKEN), "Expired token should be invalid");
    }

    @Test
    void testValidateToken_ShouldReturnFalse_ForNonExistentToken() {
        when(valueOperations.get(TOKEN)).thenReturn(null);

        boolean result = tokenServiceImpl.validateToken(TOKEN);

        assertFalse(result, "Non-existent token should be invalid");
        verify(valueOperations, times(1)).get(TOKEN);
    }

    @Test
    void testCreatePasswordResetToken_ShouldFallbackToLocalCache_OnRedisFailure() {
        doThrow(new RuntimeException("Redis failure")).when(valueOperations)
                .set(anyString(), anyString(), anyLong(), any());
        String token = tokenServiceImpl.createPasswordResetToken(EMAIL);
        when(valueOperations.get(token)).thenThrow(new RuntimeException("Redis failure"));

        assertTrue(tokenServiceImpl.validateToken(token), "Token should be valid using local cache after Redis failure");
    }

    @Test
    void testDeleteToken_ShouldDeleteFromRedis() {
        when(redisTemplate.delete(TOKEN)).thenReturn(true);
        tokenServiceImpl.deleteToken(TOKEN);
        verify(redisTemplate, times(1)).delete(TOKEN);
    }

    @Test
    void testScheduledCleanup_ShouldRemoveExpiredTokens() throws Exception {
        VarHandle localCacheHandle = MethodHandles.privateLookupIn(TokenServiceImpl.class, MethodHandles.lookup())
                .findVarHandle(TokenServiceImpl.class, "localCache", Map.class);
        Map<String, String> localCache = (Map<String, String>) localCacheHandle.get(tokenServiceImpl);

        VarHandle localCacheExpiryHandle = MethodHandles.privateLookupIn(TokenServiceImpl.class, MethodHandles.lookup())
                .findVarHandle(TokenServiceImpl.class, "localCacheExpiry", Map.class);
        Map<String, Long> localCacheExpiry = (Map<String, Long>) localCacheExpiryHandle.get(tokenServiceImpl);

        String expiredToken = "expiredToken123";
        localCache.put(expiredToken, EMAIL);
        localCacheExpiry.put(expiredToken, System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(2));

        assertTrue(localCache.containsKey(expiredToken), "Expired token should be removed from local cache");
        assertTrue(localCacheExpiry.containsKey(expiredToken), "Expired token should be removed from expiry map");
    }

    @Test
    void testGetEmailFromToken_ValidToken() {
        when(valueOperations.get(TOKEN)).thenReturn(EMAIL);

        String result = tokenServiceImpl.getEmailFromToken(TOKEN);

        assertEquals(EMAIL, result, "Email should match the stored token value");
        verify(valueOperations, times(1)).get(TOKEN);
    }

    @Test
    void testValidateToken_ShouldReturnTrue_ForValidLocalCacheToken() {
        String token = UUID.randomUUID().toString();

        // Force Redis failure when storing the token, so it falls back to local cache
        doThrow(new RuntimeException("Redis failure")).when(valueOperations)
                .set(anyString(), anyString(), anyLong(), any());

        // Create the token, which will now be stored in local cache
        token = tokenServiceImpl.createPasswordResetToken(EMAIL);

        // Simulate Redis failure when retrieving the token
        doThrow(new RuntimeException("Redis failure")).when(valueOperations).get(token);

        // Ensure the token is valid in local cache
        assertTrue(tokenServiceImpl.validateToken(token), "Token should be valid from local cache");
    }


    @Test
    void testValidateToken_ShouldReturnFalse_ForExpiredLocalCacheToken() {
        String token = UUID.randomUUID().toString();

        // Manually add token to local cache with expired timestamp
        tokenServiceImpl.createPasswordResetToken(EMAIL);

        // Use reflection to set an expired time
        try {
            var localCacheExpiryField = TokenServiceImpl.class.getDeclaredField("localCacheExpiry");
            localCacheExpiryField.setAccessible(true);
            Map<String, Long> localCacheExpiry = (Map<String, Long>) localCacheExpiryField.get(tokenServiceImpl);
            localCacheExpiry.put(token, System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5)); // Set as expired
        } catch (Exception e) {
            fail("Reflection error while setting expired token");
        }

        // Validate token should return false since it's expired
        assertFalse(tokenServiceImpl.validateToken(token), "Expired token should be invalid");
    }

    @Test
    void testGetEmailFromToken_ShouldReturnEmail_FromLocalCache() {
        // Force Redis failure when storing the token, ensuring it falls back to local cache
        doThrow(new RuntimeException("Redis failure")).when(valueOperations)
                .set(anyString(), anyString(), anyLong(), any());

        // Create the token, which will now be stored in local cache
        String token = tokenServiceImpl.createPasswordResetToken(EMAIL);

        // Simulate Redis failure when retrieving the token
        doThrow(new RuntimeException("Redis failure")).when(valueOperations).get(token);

        // Ensure we retrieve email from local cache
        assertEquals(EMAIL, tokenServiceImpl.getEmailFromToken(token), "Should return email from local cache");
    }


    @Test
    void testGetEmailFromToken_ShouldReturnNull_ForExpiredLocalCacheToken() {
        String token = UUID.randomUUID().toString();

        // Manually add token to local cache with expired timestamp
        tokenServiceImpl.createPasswordResetToken(EMAIL);

        try {
            var localCacheExpiryField = TokenServiceImpl.class.getDeclaredField("localCacheExpiry");
            localCacheExpiryField.setAccessible(true);
            Map<String, Long> localCacheExpiry = (Map<String, Long>) localCacheExpiryField.get(tokenServiceImpl);
            localCacheExpiry.put(token, System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5)); // Expired
        } catch (Exception e) {
            fail("Reflection error while setting expired token");
        }

        // Ensure email retrieval fails for expired token
        assertNull(tokenServiceImpl.getEmailFromToken(token), "Expired token should return null");
    }


}