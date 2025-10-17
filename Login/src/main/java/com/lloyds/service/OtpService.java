package com.lloyds.service;

public interface OtpService {
    String generateOtp(String email);
    void storeOtp(String email, String otp);
    boolean verifyOtp(String email, String otp);
}