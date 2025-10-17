package com.lloyds.dto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
 class ErrorResponseTest {
    private ErrorResponse errorResponse;
    @BeforeEach
     void setUp() {
        errorResponse = new ErrorResponse(404, "Not Found");
    }
    @Test
     void testConstructor() {
        ErrorResponse response = new ErrorResponse(500, "Internal Server Error");
        assertNotNull(response, "The ErrorResponse object should not be null.");
        assertEquals(500, response.getStatus(), "The status should be set by the constructor.");
        assertEquals("Internal Server Error", response.getMessage(), "The message should be set by the constructor.");
    }
    @Test
     void testGetters() {
        assertEquals(404, errorResponse.getStatus(), "The status should be retrieved correctly.");
        assertEquals("Not Found", errorResponse.getMessage(), "The message should be retrieved correctly.");
    }
    @Test
     void testSetters() {
        errorResponse.setStatus(400);
        errorResponse.setMessage("Bad Request");
        assertEquals(400, errorResponse.getStatus(), "The status should be updated correctly.");
        assertEquals("Bad Request", errorResponse.getMessage(), "The message should be updated correctly.");
    }
}
