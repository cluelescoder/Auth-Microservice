package com.lloyds.utils;

import com.lloyds.exception.KeyLoadingException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
@Slf4j
@Component
public class EncryptionUtils {
    private KeyPair keyPair;

    @Value("${rsa.public.key:}")
    private String publicKeyStr;

    @Value("${rsa.private.key:}")
    private String privateKeyStr;

    @PostConstruct
    protected void init() {
        try {
            this.keyPair = loadKeyPairFromProperties();
            log.info("RSA KeyPair loaded successfully.");
        } catch (Exception e) {
            log.error("Failed to load RSA key pair", e);
            throw new KeyLoadingException("Failed to load RSA key pair");
        }
    }

    private KeyPair loadKeyPairFromProperties() throws NoSuchAlgorithmException, InvalidKeySpecException {
        if (publicKeyStr == null || publicKeyStr.isEmpty()) {
            throw new IllegalArgumentException("Public key string is empty or null");
        }
        if (privateKeyStr == null || privateKeyStr.isEmpty()) {
            throw new IllegalArgumentException("Private key string is empty or null");
        }
        byte[] publicBytes = Base64.getDecoder().decode(publicKeyStr);
        byte[] privateBytes = Base64.getDecoder().decode(privateKeyStr);

        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(publicBytes));
        PrivateKey privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateBytes));

        return new KeyPair(publicKey, privateKey);
    }

    public String decrypt(String encryptedData) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        log.info("Decrypting data...");
        log.info("Using Private Key");

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate());

        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));

        return new String(decryptedBytes);
    }
}