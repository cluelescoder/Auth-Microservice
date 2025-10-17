package com.lloyds.utils;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

 class TokenUtilTest {

    @Test
     void testGeneratePasswordResetToken() {
        String token = TokenUtil.generatePasswordResetToken();
        assertNotNull(token, "The generated token should not be null.");
        assertEquals(32, token.length(), "The token should have a length of 32 characters.");
        assertTrue(token.matches("^[A-Za-z0-9_-]+$"), "The token should be URL-safe.");
    }

    @Test
     void testGetExpirationTimeInMillis() {
        long expirationTime = TokenUtil.getExpirationTimeInMillis();
        long currentTime = System.currentTimeMillis();
        long expectedExpirationTime = currentTime + (15 * 60 * 1000);
        assertTrue(expirationTime >= expectedExpirationTime && expirationTime < expectedExpirationTime + 1000,
                "The expiration time should be 15 minutes from the current time.");
    }

    @Test
     void testClassDeclaration() throws Exception {
        Constructor<TokenUtil> constructor = TokenUtil.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        TokenUtil instance = constructor.newInstance();
        assertNotNull(instance, "The TokenUtil instance should not be null.");
    }
}
