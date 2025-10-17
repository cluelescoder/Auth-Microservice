package com.lloyds.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilsTest {

    private PasswordUtils passwordUtils;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordUtils = new PasswordUtils();
        passwordEncoder = new BCryptPasswordEncoder();
    }

    @Test
    void testHashPassword() {
        String rawPassword = "Test@123";
        String hashedPassword = PasswordUtils.hashPassword(rawPassword);

        assertNotNull(hashedPassword);
        assertNotEquals(rawPassword, hashedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, hashedPassword));
    }

    @Test
    void testIsPasswordCorrect() {
        String rawPassword = "Test@123";
        String hashedPassword = passwordEncoder.encode(rawPassword);

        assertTrue(passwordUtils.isPasswordCorrect(rawPassword, hashedPassword));
        assertFalse(passwordUtils.isPasswordCorrect("WrongPassword", hashedPassword));
    }
}
