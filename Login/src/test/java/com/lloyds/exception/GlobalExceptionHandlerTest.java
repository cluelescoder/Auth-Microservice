package com.lloyds.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

 class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @BeforeEach
     void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
    }

    @Test
     void testHandleResourceNotFound() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Resource not found");
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleResourceNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Resource not found", Objects.requireNonNull(response.getBody()).get("message"));
    }

    @Test
     void testHandleAuthenticationException() {
        AuthenticationException ex = new AuthenticationException("Authentication failed");
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleAuthenticationException(ex);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Authentication failed", Objects.requireNonNull(response.getBody()).get("message"));
    }

    @Test
     void testHandleServerErrorException() {
        ServerErrorException ex = new ServerErrorException("Server error");
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleServerError(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Service temporarily unavailable", Objects.requireNonNull(response.getBody()).get("message"));
    }

    @Test
     void testHandleUserNotFoundException() {
        UserNotFoundException ex = new UserNotFoundException("User not found");
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleUserNotFoundException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("User not found", Objects.requireNonNull(response.getBody()).get("message"));
    }

    @Test
     void testHandleGenericException() {
        Exception ex = new Exception("Generic error");
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred", Objects.requireNonNull(response.getBody()).get("message"));
    }

    @Test
     void testHandleExpiredJwtException() {
        ExpiredJwtException ex = mock(ExpiredJwtException.class);
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleExpiredJwtException(ex);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Token has expired, please login again", Objects.requireNonNull(response.getBody()).get("message"));
    }

    @Test
     void testHandleJwtException() {
        JwtException ex = new JwtException("Invalid token");
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleJwtException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid or malformed token", Objects.requireNonNull(response.getBody()).get("message"));
    }

    @Test
     void testHandleCustomException() {
        CustomException ex = new CustomException("Custom error");
        ResponseEntity<Map<String, String>> response = globalExceptionHandler.handleCustomException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Custom error", Objects.requireNonNull(response.getBody()).get("error"));
    }

    @Test
     void testHandleValidationException() {
        // Mock BindingResult with validation errors
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError1 = new FieldError("user", "email", "Email is invalid");
        FieldError fieldError2 = new FieldError("user", "password", "Password must be at least 8 characters");

        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError1, fieldError2));

        // Mock MethodArgumentNotValidException
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        // Call the handler method
        ResponseEntity<Map<String, String>> response = globalExceptionHandler.handleValidationException(ex);

        // Assertions
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(2, Objects.requireNonNull(response.getBody()).size());
        assertEquals("Email is invalid", response.getBody().get("email"));
        assertEquals("Password must be at least 8 characters", response.getBody().get("password"));
    }

    @Test
     void testHandleJsonProcessException() {
        JsonProcessException ex = new JsonProcessException("JSON processing failed");
        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleJsonProcess(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("JSON processing failed", Objects.requireNonNull(response.getBody()).get("message"));
    }

    @Test
    void testHandleKeyLoadingException() {
       KeyLoadingException ex = new KeyLoadingException("Key loading failed");
       ResponseEntity<Map<String, String>> response = globalExceptionHandler.handleKeyLoadingException(ex);

       assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
       assertEquals("Key loading failed", response.getBody().get("error"));
    }




}
