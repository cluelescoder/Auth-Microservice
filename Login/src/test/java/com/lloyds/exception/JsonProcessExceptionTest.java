package com.lloyds.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

 class JsonProcessExceptionTest {

    @Test
     void testJsonProcessExceptionMessage() {
        String errorMessage = "JSON processing error occurred";
        JsonProcessException exception = new JsonProcessException(errorMessage);

        // Verify that the exception is not null
        assertNotNull(exception);

        // Verify that the exception message is correctly set
        assertEquals(errorMessage, exception.getMessage());
    }
}
