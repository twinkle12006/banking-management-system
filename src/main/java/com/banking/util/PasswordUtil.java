package com.banking.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Thin wrapper around BCrypt for PIN / password hashing.
 *
 * <p>BCrypt is intentionally slow (work factor 12 ≈ ~200–300 ms per
 * hash) which makes brute-force and dictionary attacks impractical,
 * even if the database is compromised.  Salts are embedded in the
 * hash string automatically, so we never need to store them separately.
 *
 * <p>Plain-text PINs are never stored and never logged.
 */
public class PasswordUtil {

    private static final int BCRYPT_WORK_FACTOR = 12;

    /**
     * Returns the BCrypt hash of {@code rawPin}.
     */
    public static String hash(String rawPin) {
        return BCrypt.hashpw(rawPin, BCrypt.gensalt(BCRYPT_WORK_FACTOR));
    }

    /**
     * Returns {@code true} if {@code rawPin} matches {@code storedHash}.
     */
    public static boolean verify(String rawPin, String storedHash) {
        if (rawPin == null || storedHash == null) return false;
        return BCrypt.checkpw(rawPin, storedHash);
    }

    private PasswordUtil() {}
}
