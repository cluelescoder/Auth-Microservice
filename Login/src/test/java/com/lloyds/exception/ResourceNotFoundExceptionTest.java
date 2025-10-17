package com.lloyds.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceNotFoundExceptionTest {

    @Test
     void testResourceNotFoundExceptionInitialization() {
        // Arrange
        String expectedMessage = "Resource not found";

        // Act
        ResourceNotFoundException exception = new ResourceNotFoundException(expectedMessage);

        // Assert
        assertNotNull(exception, "ResourceNotFoundException object should not be null");
        assertEquals(expectedMessage, exception.getMessage(), "Exception message should match the expected value");
    }

    @Test
     void testResourceNotFoundExceptionWithNullMessage() {
        // Act
        ResourceNotFoundException exception = new ResourceNotFoundException(null);

        // Assert
        assertNotNull(exception, "ResourceNotFoundException object should not be null");
        assertNull(exception.getMessage(), "Exception message should be null");
    }
}
