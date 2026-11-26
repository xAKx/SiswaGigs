package com.siswagigs.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHash {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String FORMAT = "pbkdf2-sha256";
    private static final int ITERATIONS = 600_000;
    private static final int MAX_ITERATIONS = 2_000_000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH_BITS = 256;

    private PasswordHash() {
    }

    public static String create(String password) throws GeneralSecurityException {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        byte[] hash = deriveKey(password, salt, ITERATIONS);
        Base64.Encoder base64 = Base64.getEncoder().withoutPadding();
        return FORMAT + "$" + ITERATIONS + "$" + base64.encodeToString(salt)
                + "$" + base64.encodeToString(hash);
    }

    public static boolean matches(String password, String storedHash)
            throws GeneralSecurityException {
        if (storedHash == null) {
            // Perform the same derivation when an address has no account.
            deriveKey(password, new byte[SALT_LENGTH], ITERATIONS);
            return false;
        }

        String[] parts = storedHash.split("\\$", -1);
        if (parts.length != 4 || !FORMAT.equals(parts[0])) {
            return false;
        }

        int iterations;
        byte[] salt;
        byte[] expectedHash;
        try {
            iterations = Integer.parseInt(parts[1]);
            Base64.Decoder base64 = Base64.getDecoder();
            salt = base64.decode(parts[2]);
            expectedHash = base64.decode(parts[3]);
        } catch (IllegalArgumentException ex) {
            return false;
        }
        if (iterations < 1 || iterations > MAX_ITERATIONS || salt.length != SALT_LENGTH
                || expectedHash.length != KEY_LENGTH_BITS / Byte.SIZE) {
            return false;
        }
        return MessageDigest.isEqual(expectedHash, deriveKey(password, salt, iterations));
    }

    private static byte[] deriveKey(String password, byte[] salt, int iterations)
            throws GeneralSecurityException {
        char[] characters = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(characters, salt, iterations, KEY_LENGTH_BITS);
        Arrays.fill(characters, '\0');
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
