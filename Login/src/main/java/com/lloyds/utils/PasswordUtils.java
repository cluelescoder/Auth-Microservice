package com.lloyds.utils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordUtils
{

    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Hashes a password using BCrypt.
     *
     * @param password The plaintext password.
     * @return The hashed password.
     */
    public static String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    public boolean isPasswordCorrect(String inputPassword, String hashedPassword)
    {
        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        return bCryptPasswordEncoder.matches(inputPassword, hashedPassword);
    }


}