package com.lloyds.utils;

import com.lloyds.exception.KeyLoadingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.Cipher;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilsTest {

    @InjectMocks
    private EncryptionUtils encryptionUtils;

    private String publicKeyStr;
    private String privateKeyStr;
    private KeyPair keyPair;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        keyPair = keyGen.generateKeyPair();

        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();

        publicKeyStr = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        privateKeyStr = Base64.getEncoder().encodeToString(privateKey.getEncoded());

        ReflectionTestUtils.setField(encryptionUtils, "publicKeyStr", publicKeyStr);
        ReflectionTestUtils.setField(encryptionUtils, "privateKeyStr", privateKeyStr);
        encryptionUtils.init();
    }

    @Test
    void testDecrypt() throws Exception {
        String originalText = "Hello, World!";
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());
        String encryptedText = Base64.getEncoder().encodeToString(cipher.doFinal(originalText.getBytes()));

        String decryptedText = encryptionUtils.decrypt(encryptedText);

        assertNotNull(decryptedText);
        assertEquals(originalText, decryptedText);
    }

    @Test
    void testLoadKeyPairFromPropertiesWithEmptyKeys() {
        ReflectionTestUtils.setField(encryptionUtils, "publicKeyStr", "");
        ReflectionTestUtils.setField(encryptionUtils, "privateKeyStr", "");

        Exception exception = assertThrows(RuntimeException.class, encryptionUtils::init);
        assertTrue(exception.getMessage().contains("Failed to load RSA key pair"));
    }

    @Test
    void testLoadKeyPairFromProperties_WithEmptyPublicKey_ShouldThrowException() {
        EncryptionUtils encryptionUtils = new EncryptionUtils();
        ReflectionTestUtils.setField(encryptionUtils, "publicKeyStr", "");
        ReflectionTestUtils.setField(encryptionUtils, "privateKeyStr", "validPrivateKeyString");

        KeyLoadingException exception = assertThrows(KeyLoadingException.class, encryptionUtils::init);
        assertEquals("Failed to load RSA key pair", exception.getMessage());
    }

    @Test
    void testLoadKeyPairFromProperties_WithEmptyPrivateKey_ShouldThrowException() {
        EncryptionUtils encryptionUtils = new EncryptionUtils();
        ReflectionTestUtils.setField(encryptionUtils, "publicKeyStr", "validPublicKeyString");
        ReflectionTestUtils.setField(encryptionUtils, "privateKeyStr", "");

        KeyLoadingException exception = assertThrows(KeyLoadingException.class, encryptionUtils::init);
        assertEquals("Failed to load RSA key pair", exception.getMessage());
    }


    @Test
    void testLoadKeyPairFromProperties_NullPrivateKey_ShouldThrowIllegalArgumentException() {
        ReflectionTestUtils.setField(encryptionUtils, "publicKeyStr", "validPublicKeyString");
        ReflectionTestUtils.setField(encryptionUtils, "privateKeyStr", null);

        KeyLoadingException exception = assertThrows(KeyLoadingException.class, encryptionUtils::init);
        assertEquals("Failed to load RSA key pair", exception.getMessage());
    }

    @Test
    void testLoadKeyPairFromProperties_EmptyPrivateKey_ShouldThrowIllegalArgumentException() {
        ReflectionTestUtils.setField(encryptionUtils, "publicKeyStr", "validPublicKeyString");
        ReflectionTestUtils.setField(encryptionUtils, "privateKeyStr", "");

        KeyLoadingException exception = assertThrows(KeyLoadingException.class, encryptionUtils::init);
        assertEquals("Failed to load RSA key pair", exception.getMessage());
    }

    @Test
    void testLoadKeyPairFromProperties_NullPublicKey_ShouldThrowIllegalArgumentException() {
        ReflectionTestUtils.setField(encryptionUtils, "publicKeyStr", null);
        ReflectionTestUtils.setField(encryptionUtils, "privateKeyStr", "validPrivateKeyString");

        KeyLoadingException exception = assertThrows(KeyLoadingException.class, encryptionUtils::init);
        assertEquals("Failed to load RSA key pair", exception.getMessage());
    }

    @Test
    void testLoadKeyPairFromProperties_EmptyPublicKey_ShouldThrowIllegalArgumentException() {
        ReflectionTestUtils.setField(encryptionUtils, "publicKeyStr", "");
        ReflectionTestUtils.setField(encryptionUtils, "privateKeyStr", "validPrivateKeyString");

        KeyLoadingException exception = assertThrows(KeyLoadingException.class, encryptionUtils::init);
        assertEquals("Failed to load RSA key pair", exception.getMessage());
    }




}
