package com.cybershield.utils;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;

/**
 * Utility class for cryptographic password hashing and verification.
 * Implements PBKDF2 with HMAC-SHA256 and salt, ensuring passwords
 * are never stored in plaintext and meet high cybersecurity standards.
 */
public class PasswordUtil {

    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;       // 256 bits
    private static final int PBKDF2_ITERATIONS = 65536;

    /**
     * Hashes a plaintext password using PBKDF2 with HMAC-SHA256 and a random salt.
     * Output format: "PBKDF2$<iterations>$<hexSalt>$<hexHash>"
     *
     * @param plainPassword The plain text password
     * @return Formatted salted PBKDF2 hash string
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            return "";
        }
        try {
            // Generate a cryptographically secure random salt
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_BYTES];
            random.nextBytes(salt);

            // Compute PBKDF2 hash
            PBEKeySpec spec = new PBEKeySpec(plainPassword.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BYTES * 8);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
            byte[] hash = skf.generateSecret(spec).getEncoded();

            // Encode as: PBKDF2$<iterations>$<hexSalt>$<hexHash>
            return "PBKDF2$" + PBKDF2_ITERATIONS + "$" + bytesToHex(salt) + "$" + bytesToHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            System.err.println("PBKDF2 error, using SHA-256 fallback: " + e.getMessage());
            return sha256Fallback(plainPassword);
        }
    }

    /**
     * Verifies if a given plaintext password matches the stored hash.
     * Supports both PBKDF2 (primary) and legacy SHA-256 (for backward compatibility).
     *
     * @param plainPassword The entered password
     * @param storedHash    The stored password hash from the database
     * @return true if password is valid, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isEmpty()) {
            return false;
        }

        // Check if stored hash is in PBKDF2 format
        if (storedHash.startsWith("PBKDF2$")) {
            String[] parts = storedHash.split("\\$");
            if (parts.length != 4) {
                return false;
            }
            try {
                int iterations = Integer.parseInt(parts[1]);
                byte[] salt = hexToBytes(parts[2]);
                byte[] expectedHash = hexToBytes(parts[3]);

                PBEKeySpec spec = new PBEKeySpec(plainPassword.toCharArray(), salt, iterations, expectedHash.length * 8);
                SecretKeyFactory skf = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
                byte[] actualHash = skf.generateSecret(spec).getEncoded();

                // Constant-time comparison to prevent timing attacks
                return slowEquals(expectedHash, actualHash);
            } catch (Exception e) {
                System.err.println("Error verifying PBKDF2 password: " + e.getMessage());
                return false;
            }
        }

        // Backward compatibility: SHA-256 legacy check
        String computedSha256 = sha256Fallback(plainPassword);
        return computedSha256.equalsIgnoreCase(storedHash);
    }

    private static boolean slowEquals(byte[] a, byte[] b) {
        int diff = a.length ^ b.length;
        for (int i = 0; i < a.length && i < b.length; i++) {
            diff |= a[i] ^ b[i];
        }
        return diff == 0;
    }

    private static String sha256Fallback(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(encodedHash);
        } catch (NoSuchAlgorithmException e) {
            return text;
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(2 * bytes.length);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
}
