package com.lloyds.utils;

import java.security.SecureRandom;
import java.util.Base64;
public class TokenUtil {

    private TokenUtil() {}
    private static final SecureRandom random = new SecureRandom();

    public static String generatePasswordResetToken() {
        byte[] randomBytes = new byte[24];
        random.nextBytes(randomBytes);
        return Base64.getUrlEncoder().encodeToString(randomBytes);
    }
    public static long getExpirationTimeInMillis() {
        return System.currentTimeMillis() + (15 * 60 * 1000);
    }
}
