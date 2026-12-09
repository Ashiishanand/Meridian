package com.meridian.util;

import org.mindrot.jbcrypt.BCrypt;

/** Hashes and checks passwords with BCrypt. Plain text passwords are never stored. */
public final class PasswordUtil {

    private PasswordUtil() { }

    /** @return a salted BCrypt hash (cost factor 12) of the given password */
    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    /**
     * Checks a login attempt against the stored hash.
     * @return true if the password is correct; false for a wrong password or a malformed hash
     */
    public static boolean matches(String plainPassword, String storedHash) {
        try {
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
