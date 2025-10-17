package com.lloyds.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

 class OtpDetailsTest {

    @Test
     void testOtpDetailsInitialization() {
        // Act
        OtpDetails otpDetails = new OtpDetails();

        // Assert
        assertNotNull(otpDetails, "OtpDetails object should not be null");
        assertNull(otpDetails.getOtp(), "OTP should be null since it's not initialized");
        assertNull(otpDetails.getExpiryTime(), "Expiry time should be null since it's not initialized");
    }

    @Test
     void testOtpDetailsConstructorWithParameters() {
        // Arrange
        String otp = "123456";
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(10);

        // Act
        OtpDetails otpDetails = new OtpDetails(otp, expiryTime);

        // Assert
        assertEquals(otp, otpDetails.getOtp(), "Constructor should initialize OTP correctly");
        assertEquals(expiryTime, otpDetails.getExpiryTime(), "Constructor should initialize expiry time correctly");
    }


    @Test
     void testOtpDetailsGetters() {
        // Arrange
        String otp = "654321";
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(10);

        // Act
        OtpDetails otpDetails = new OtpDetails();
        otpDetails.setOtp(otp);
        otpDetails.setExpiryTime(expiryTime);

        // Assert
        assertEquals(otp, otpDetails.getOtp(), "getOtp() should return the correct OTP");
        assertEquals(expiryTime, otpDetails.getExpiryTime(), "getExpiryTime() should return the correct expiry time");
    }


    @Test
     void testOtpDetailsSetters() {
        // Arrange
        OtpDetails otpDetails = new OtpDetails();
        String newOtp = "999999";
        String newEmail = "test@example.com";
        LocalDateTime newExpiryTime = LocalDateTime.now().plusMinutes(15);

        // Act
        otpDetails.setOtp(newOtp);
        otpDetails.setEmail(newEmail);
        otpDetails.setExpiryTime(newExpiryTime);

        // Assert
        assertEquals(newOtp, otpDetails.getOtp(), "setOtp() should update the OTP correctly");
        assertEquals(newEmail, otpDetails.getEmail(), "setEmail() should update the email correctly");
        assertEquals(newExpiryTime, otpDetails.getExpiryTime(), "setExpiryTime() should update the expiry time correctly");
    }
}
