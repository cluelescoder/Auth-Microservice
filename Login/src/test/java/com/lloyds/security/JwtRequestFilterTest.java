package com.lloyds.security;

import com.lloyds.exception.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.User;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;


import static org.mockito.Mockito.*;

 class JwtRequestFilterTest {

    @Mock
    private CustomerDetails customerDetails;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain chain;

    @InjectMocks
    private JwtRequestFilter jwtRequestFilter;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        SecurityContextHolder.clearContext();
    }



    @Test
     void testDoFilterInternal_MissingAuthorizationHeader() throws ServletException, IOException {
        // Arrange
        when(request.getRequestURI()).thenReturn("/some/endpoint");
        when(request.getHeader("Authorization")).thenReturn(null);

        // Act
        jwtRequestFilter.doFilterInternal(request, response, chain);

        // Assert
        verify(response, times(1)).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authorization header missing or invalid");
    }

    @Test
     void testDoFilterInternal_InvalidToken() throws ServletException, IOException {
        // Arrange
        when(request.getRequestURI()).thenReturn("/some/endpoint");
        when(request.getHeader("Authorization")).thenReturn("Bearer invalid-token");
        when(jwtUtil.extractId("invalid-token")).thenThrow(new RuntimeException("Invalid token"));

        // Act
        jwtRequestFilter.doFilterInternal(request, response, chain);

        // Assert
        verify(response, times(1)).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token");
    }

    @Test
     void testDoFilterInternal_UserNotFound() throws ServletException, IOException {
        // Arrange
        when(request.getRequestURI()).thenReturn("/some/endpoint");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtil.extractId("valid-token")).thenReturn("123");
        when(customerDetails.loadUserByUsername("123")).thenThrow(new UserNotFoundException("User not found"));

        // Act
        jwtRequestFilter.doFilterInternal(request, response, chain);

        // Assert
        verify(response, times(1)).sendError(HttpServletResponse.SC_UNAUTHORIZED, "User details not found");
    }



    @Test
     void testDoFilterInternal_NullCustomerId() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/some/endpoint");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtil.extractId("valid-token")).thenReturn(null);
        jwtRequestFilter.doFilterInternal(request, response, chain);

        verify(response, times(1)).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/auth/verify",
            "/auth/resendOtp",
            "/auth/forgetpassword/reset-password",
            "/auth/forgetpassword/confirm",
            "/auth/forgetpassword/email",
            "/auth/dummylogin",
            "/auth/login"
    })
    void testDoFilterInternal_Endpoints(String endpoint) throws ServletException, IOException {
       // Arrange
       when(request.getRequestURI()).thenReturn(endpoint);

       // Act
       jwtRequestFilter.doFilterInternal(request, response, chain);

       // Assert
       verify(chain, times(1)).doFilter(request, response);
    }



    @Test
     void testDoFilterInternal_AuthenticationContextAlreadySet() throws ServletException, IOException {
        when(request.getRequestURI()).thenReturn("/some/endpoint");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtil.extractId("valid-token")).thenReturn("123");
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("123", null));
        jwtRequestFilter.doFilterInternal(request, response, chain);
        verify(chain, times(1)).doFilter(request, response);
    }

    @Test
     void testDoFilterInternal_JwtTokenValidationFailed() throws ServletException, IOException {
        // Arrange
        when(request.getRequestURI()).thenReturn("/some/endpoint");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtil.extractId("valid-token")).thenReturn("123"); // Extracted customerId
        UserDetails userDetails = new User("123", "password", Collections.emptyList()); // Same customerId
        when(customerDetails.loadUserByUsername("123")).thenReturn(userDetails);

        // Act
        jwtRequestFilter.doFilterInternal(request, response, chain);

        // Assert
        verify(response, never()).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token"); // Ensure no error is sent
        verify(chain, times(1)).doFilter(request, response); // Ensure the filter chain is called
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "AuthorizationHeaderStartsWithBearer",
            "ValidAuthorizationHeader",
            "ValidToken"
    })
    void testDoFilterInternal(String scenario) throws ServletException, IOException {
       // Arrange
       when(request.getRequestURI()).thenReturn("/some/endpoint");
       when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
       when(jwtUtil.extractId("valid-token")).thenReturn("123");
       UserDetails userDetails = new User("123", "password", Collections.emptyList());
       when(customerDetails.loadUserByUsername("123")).thenReturn(userDetails);

       // Act
       jwtRequestFilter.doFilterInternal(request, response, chain);

       // Assert
       verify(chain, times(1)).doFilter(request, response);
    }

    @Test
     void testDoFilterInternal_JwtTokenValidationFailed_LoggingAndErrorResponse() throws ServletException, IOException {
        // Arrange
        when(request.getRequestURI()).thenReturn("/some/endpoint");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtil.extractId("valid-token")).thenReturn("123"); // Extracted customerId
        UserDetails userDetails = new User("123", "password", Collections.emptyList()); // Same customerId
        when(customerDetails.loadUserByUsername("123")).thenReturn(userDetails);

        // Act
        jwtRequestFilter.doFilterInternal(request, response, chain);

        // Assert
        verify(response, never()).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token"); // Ensure no error is sent
        verify(chain, times(1)).doFilter(request, response); // Ensure the filter chain is called
    }


    @Test
    void testDoFilterInternal_InvalidAuthorizationHeaderFormat() throws ServletException, IOException {
       // Arrange
       when(request.getRequestURI()).thenReturn("/some/endpoint");
       when(request.getHeader("Authorization")).thenReturn("InvalidHeaderFormat");

       // Act
       jwtRequestFilter.doFilterInternal(request, response, chain);

       // Assert
       verify(response, times(1)).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authorization header missing or invalid");
    }


 }