package com.lloyds.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationExceptionTest {

    @Test
     void testAuthenticationExceptionInitialization() {
        // Arrange
        String expectedMessage = "Authentication failed";

        // Act
        AuthenticationException exception = new AuthenticationException(expectedMessage);

        // Assert
        assertNotNull(exception, "AuthenticationException object should not be null");
        assertEquals(expectedMessage, exception.getMessage(), "Exception message should match the expected value");
    }

    @Test
     void testAuthenticationExceptionWithNullMessage() {
        // Act
        AuthenticationException exception = new AuthenticationException(null);

        // Assert
        assertNotNull(exception, "AuthenticationException object should not be null");
        assertNull(exception.getMessage(), "Exception message should be null");
    }
}
