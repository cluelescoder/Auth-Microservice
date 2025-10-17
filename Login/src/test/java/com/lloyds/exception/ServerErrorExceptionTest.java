package com.lloyds.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServerErrorExceptionTest {

    @Test
     void testServerErrorExceptionInitialization() {
        // Arrange
        String expectedMessage = "Internal server error occurred";

        // Act
        ServerErrorException exception = new ServerErrorException(expectedMessage);

        // Assert
        assertNotNull(exception, "ServerErrorException object should not be null");
        assertEquals(expectedMessage, exception.getMessage(), "Exception message should match the expected value");
    }

    @Test
     void testServerErrorExceptionWithNullMessage() {
        // Act
        ServerErrorException exception = new ServerErrorException(null);

        // Assert
        assertNotNull(exception, "ServerErrorException object should not be null");
        assertNull(exception.getMessage(), "Exception message should be null");
    }
}
