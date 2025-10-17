package com.lloyds.service;

public interface TokenService {
    String createPasswordResetToken(String email);
    boolean validateToken(String token);
    String getEmailFromToken(String token);
    void deleteToken(String token);
}
