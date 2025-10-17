package com.lloyds.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

 class OtpServiceImplTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private OtpServiceImpl otpService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
     void testGenerateOtp() {
        // Act
        String otp = otpService.generateOtp("test@example.com");

        // Assert
        assertNotNull(otp, "Generated OTP should not be null");
        assertEquals(6, otp.length(), "Generated OTP should be 6 digits long");
        assertTrue(otp.matches("\\d{6}"), "Generated OTP should only contain digits");
    }

    @Test
     void testStoreOtp() {
        // Arrange
        String email = "test@example.com";
        String otp = "123456";

        // Act
        otpService.storeOtp(email, otp);

        // Assert
        verify(valueOperations, times(1)).set(email, otp, 5L, TimeUnit.MINUTES);
    }

    @Test
     void testVerifyOtp_Success() {
        // Arrange
        String email = "test@example.com";
        String otp = "123456";
        when(valueOperations.get(email)).thenReturn(otp);

        // Act
        boolean isVerified = otpService.verifyOtp(email, otp);

        // Assert
        assertTrue(isVerified, "OTP should be verified successfully");
    }

    @Test
     void testVerifyOtp_Failure() {
        // Arrange
        String email = "test@example.com";
        String otp = "123456";
        when(valueOperations.get(email)).thenReturn("654321");

        // Act
        boolean isVerified = otpService.verifyOtp(email, otp);

        // Assert
        assertFalse(isVerified, "OTP should not be verified if it does not match");
    }

    @Test
     void testVerifyOtp_Expired() {
        // Arrange
        String email = "test@example.com";
        String otp = "123456";
        when(valueOperations.get(email)).thenReturn(null);

        // Act
        boolean isVerified = otpService.verifyOtp(email, otp);

        // Assert
        assertFalse(isVerified, "OTP should not be verified if it is expired");
    }
}
