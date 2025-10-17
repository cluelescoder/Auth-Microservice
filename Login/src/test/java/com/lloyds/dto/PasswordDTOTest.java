package com.lloyds.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PasswordDTOTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testValidPasswordDTO() {
        PasswordDTO passwordDTO = new PasswordDTO();
        passwordDTO.setPassword("ValidPass123");
        passwordDTO.setConfirmPassword("ValidPass123");

        Set<ConstraintViolation<PasswordDTO>> violations = validator.validate(passwordDTO);
        assertTrue(violations.isEmpty());
        assertTrue(passwordDTO.isValid());
        assertEquals("ValidPass123", passwordDTO.getPassword()); // Accessing password field
        assertEquals("ValidPass123", passwordDTO.getConfirmPassword()); // Accessing confirmPassword field
    }

    @Test
    void testPasswordBlank() {
        PasswordDTO passwordDTO = new PasswordDTO();
        passwordDTO.setPassword(null);
        passwordDTO.setConfirmPassword("ValidPass123");

        Set<ConstraintViolation<PasswordDTO>> violations = validator.validate(passwordDTO);
        assertFalse(violations.isEmpty());
        assertFalse(passwordDTO.isValid());
        assertNull(passwordDTO.getPassword()); // Accessing password field
        assertEquals("ValidPass123", passwordDTO.getConfirmPassword()); // Accessing confirmPassword field
    }

    @Test
    void testPasswordTooShort() {
        PasswordDTO passwordDTO = new PasswordDTO();
        passwordDTO.setPassword("Short1"); // Less than 8 characters
        passwordDTO.setConfirmPassword("Short1");

        Set<ConstraintViolation<PasswordDTO>> violations = validator.validate(passwordDTO);
        assertFalse(violations.isEmpty());
        assertTrue(passwordDTO.isValid());
        assertEquals("Short1", passwordDTO.getPassword()); // Accessing password field
        assertEquals("Short1", passwordDTO.getConfirmPassword()); // Accessing confirmPassword field
    }

    @Test
    void testConfirmPasswordBlank() {
        PasswordDTO passwordDTO = new PasswordDTO();
        passwordDTO.setPassword("ValidPass123");
        passwordDTO.setConfirmPassword(null);

        Set<ConstraintViolation<PasswordDTO>> violations = validator.validate(passwordDTO);
        assertFalse(violations.isEmpty());
        assertFalse(passwordDTO.isValid());
        assertEquals("ValidPass123", passwordDTO.getPassword()); // Accessing password field
        assertNull(passwordDTO.getConfirmPassword()); // Accessing confirmPassword field
    }

    @Test
    void testPasswordsDoNotMatch() {
        PasswordDTO passwordDTO = new PasswordDTO();
        passwordDTO.setPassword("ValidPass123");
        passwordDTO.setConfirmPassword("DifferentPass123");

        Set<ConstraintViolation<PasswordDTO>> violations = validator.validate(passwordDTO);
        assertTrue(violations.isEmpty()); // No constraint violation here, but passwords don't match
        assertFalse(passwordDTO.isValid());
        assertEquals("ValidPass123", passwordDTO.getPassword()); // Accessing password field
        assertEquals("DifferentPass123", passwordDTO.getConfirmPassword()); // Accessing confirmPassword field
    }

    @Test
    void testBothPasswordsNull() {
        PasswordDTO passwordDTO = new PasswordDTO();
        passwordDTO.setPassword(null);
        passwordDTO.setConfirmPassword(null);

        Set<ConstraintViolation<PasswordDTO>> violations = validator.validate(passwordDTO);
        assertFalse(violations.isEmpty());
        assertFalse(passwordDTO.isValid());
        assertNull(passwordDTO.getPassword()); // Accessing password field
        assertNull(passwordDTO.getConfirmPassword()); // Accessing confirmPassword field
    }
}
