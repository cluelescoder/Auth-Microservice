package com.lloyds.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

 class CustomExceptionTest {

    @Test
     void testCustomExceptionInitialization() {
        // Arrange
        String expectedMessage = "An error occurred";

        // Act
        CustomException exception = new CustomException(expectedMessage);

        // Assert
        assertNotNull(exception, "CustomException object should not be null");
        assertEquals(expectedMessage, exception.getMessage(), "Exception message should match the expected value");
    }

    @Test
     void testCustomExceptionWithNullValues() {
        // Act
        CustomException exception = new CustomException(null);

        // Assert
        assertNotNull(exception, "CustomException object should not be null");
        assertNull(exception.getMessage(), "Exception message should be null");
    }
}
