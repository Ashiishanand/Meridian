package com.meridian.util;

import java.util.regex.Pattern;

/** Small input checks shared by the servlets and services. */
public final class ValidationUtil {

    // Simple email format check: name@domain.tld
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() { }

    /** @return true if the text is null, empty or only spaces */
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** @return true if the text looks like an email address */
    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL.matcher(email.trim()).matches();
    }

    /** @return true if the password has at least 8 characters, one letter and one digit */
    public static boolean isStrongPassword(String pw) {
        return pw != null && pw.length() >= 8
                && pw.chars().anyMatch(Character::isLetter)
                && pw.chars().anyMatch(Character::isDigit);
    }

    /**
     * Parses an id sent from a form.
     * @return the id, or -1 if the text is missing or not a number
     */
    public static int parseId(String s) {
        if (s == null) {
            return -1;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
