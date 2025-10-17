package com.lloyds.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserNotFoundExceptionTest {

    @Test
     void testUserNotFoundExceptionWithMessage() {
        // Arrange
        String expectedMessage = "User not found";

        // Act
        UserNotFoundException exception = new UserNotFoundException(expectedMessage);

        // Assert
        assertNotNull(exception, "UserNotFoundException object should not be null");
        assertEquals(expectedMessage, exception.getMessage(), "Exception message should match the expected value");
    }

    @Test
     void testUserNotFoundExceptionWithMessageAndCause() {
        // Arrange
        String expectedMessage = "User not found";
        Throwable expectedCause = new Throwable("Root cause");

        // Act
        UserNotFoundException exception = new UserNotFoundException(expectedMessage, expectedCause);

        // Assert
        assertNotNull(exception, "UserNotFoundException object should not be null");
        assertEquals(expectedMessage, exception.getMessage(), "Exception message should match the expected value");
        assertSame(expectedCause, exception.getCause(), "Exception cause should match the expected cause");
    }

    @Test
     void testUserNotFoundExceptionWithNullMessageAndCause() {
        // Act
        UserNotFoundException exception = new UserNotFoundException(null, null);

        // Assert
        assertNotNull(exception, "UserNotFoundException object should not be null");
        assertNull(exception.getMessage(), "Exception message should be null");
        assertNull(exception.getCause(), "Exception cause should be null");
    }
}
