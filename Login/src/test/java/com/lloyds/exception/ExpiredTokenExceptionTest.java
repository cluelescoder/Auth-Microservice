package com.lloyds.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

 class ExpiredTokenExceptionTest {

    @Test
     void testExpiredTokenExceptionInitialization() {
        // Arrange
        String expectedMessage = "Token has expired";

        // Act
        ExpiredTokenException exception = new ExpiredTokenException(expectedMessage);

        // Assert
        assertNotNull(exception, "ExpiredTokenException object should not be null");
        assertEquals(expectedMessage, exception.getMessage(), "Exception message should match the expected value");
    }

    @Test
     void testExpiredTokenExceptionWithNullMessage() {
        // Act
        ExpiredTokenException exception = new ExpiredTokenException(null);

        // Assert
        assertNotNull(exception, "ExpiredTokenException object should not be null");
        assertNull(exception.getMessage(), "Exception message should be null");
    }
}
