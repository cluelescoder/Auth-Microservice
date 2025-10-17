package com.lloyds.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

 class EmailDTOTest {

    @Test
     void testConstructorAndGetters() {
        // Arrange
        String type = "otp";
        String name = "John Doe";
        String mail = "john.doe@example.com";
        String subject = "OTP Verification";
        String messageContent = "Your OTP is 123456";

        // Act
        EmailDTO emailDTO = new EmailDTO(type, name, mail, subject, messageContent);

        // Assert
        assertEquals(type, emailDTO.getType());
        assertEquals(name, emailDTO.getName());
        assertEquals(mail, emailDTO.getMail());
        assertEquals(subject, emailDTO.getSubject());
        assertEquals(messageContent, emailDTO.getMessageContent());
    }

    @Test
     void testEmailDTOInitialization() {
        // Arrange
        String expectedType = "otp";
        String expectedName = "John Doe";
        String expectedMail = "john.doe@example.com";
        String expectedSubject = "Your One-Time Password (OTP)";
        String expectedMessageContent = "Your OTP is 123456";

        // Act
        EmailDTO emailDTO = new EmailDTO(expectedType, expectedName, expectedMail, expectedSubject, expectedMessageContent);

        // Assert
        assertEquals(expectedType, emailDTO.getType());
        assertEquals(expectedName, emailDTO.getName());
        assertEquals(expectedMail, emailDTO.getMail());
        assertEquals(expectedSubject, emailDTO.getSubject());
        assertEquals(expectedMessageContent, emailDTO.getMessageContent());
    }

    @Test
     void testEmailDTOWithNullValues() {
        // Act
        EmailDTO emailDTO = new EmailDTO(null, null, null, null, null);

        // Assert
        assertNull(emailDTO.getType());
        assertNull(emailDTO.getName());
        assertNull(emailDTO.getMail());
        assertNull(emailDTO.getSubject());
        assertNull(emailDTO.getMessageContent());
    }

    @Test
     void testImmutableFields() {
        // Arrange
        EmailDTO emailDTO1 = new EmailDTO("otp", "John Doe", "john.doe@example.com", "OTP Verification", "Your OTP is 123456");
        EmailDTO emailDTO2 = new EmailDTO("notification", "Jane Doe", "jane.doe@example.com", "Account Update", "Your account has been updated");

        // Assert
        assertNotEquals(emailDTO1, emailDTO2);
        assertNotEquals(emailDTO1.getMail(), emailDTO2.getMail());
        assertNotEquals(emailDTO1.getSubject(), emailDTO2.getSubject());
    }

    @Test
     void testSetters() {
        // Arrange
        EmailDTO emailDTO = new EmailDTO("otp", "John Doe", "john.doe@example.com", "OTP Verification", "Your OTP is 123456");

        // Act
        emailDTO.setType("notification");
        emailDTO.setName("Jane Doe");
        emailDTO.setMail("jane.doe@example.com");
        emailDTO.setSubject("Account Update");
        emailDTO.setMessageContent("Your account has been updated");
        // Assert
        assertEquals("notification", emailDTO.getType());
        assertEquals("Jane Doe", emailDTO.getName());
        assertEquals("jane.doe@example.com", emailDTO.getMail());
        assertEquals("Account Update", emailDTO.getSubject());
        assertEquals("Your account has been updated", emailDTO.getMessageContent());
    }

    @Test
     void testNoArgsConstructor() {
        // Act
        EmailDTO emailDTO = new EmailDTO();

        // Assert
        assertNull(emailDTO.getType());
        assertNull(emailDTO.getName());
        assertNull(emailDTO.getMail());
        assertNull(emailDTO.getSubject());
        assertNull(emailDTO.getMessageContent());
    }

}

