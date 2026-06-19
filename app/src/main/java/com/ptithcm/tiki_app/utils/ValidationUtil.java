package com.ptithcm.tiki_app.utils;

import java.util.regex.Pattern;

/**
 * Utility class for input validation.
 */
public class ValidationUtil {

    private static final String EMAIL_PATTERN =
        "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final String PHONE_PATTERN =
        "^[0-9\\-\\+\\s()]{10,}$";
    private static final String NAME_PATTERN =
        "^[\\p{L}\\s'-]{2,}$"; // Allow letters, spaces, hyphens, apostrophes

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return Pattern.compile(EMAIL_PATTERN).matcher(email.trim()).matches();
    }

    /**
     * Validate password (minimum 6 characters)
     */
    public static boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }
        return password.length() >= 6;
    }

    /**
     * Validate password with minimum requirements
     * - At least 8 characters
     * - Contains at least one letter
     * - Contains at least one number
     */
    public static boolean isValidStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit = password.matches(".*[0-9].*");
        return hasLetter && hasDigit;
    }

    /**
     * Validate phone number
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return Pattern.compile(PHONE_PATTERN).matcher(phone.trim()).matches();
    }

    /**
     * Validate Vietnamese phone number
     */
    public static boolean isValidVietnamPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String cleaned = phone.replaceAll("[^0-9+]", "");
        return cleaned.length() >= 10 && cleaned.length() <= 13;
    }

    /**
     * Validate name
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return name.length() >= 2 && name.length() <= 100;
    }

    /**
     * Validate address
     */
    public static boolean isValidAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            return false;
        }
        return address.length() >= 5 && address.length() <= 255;
    }

    /**
     * Check if string is empty or null
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Check if string is not empty
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * Validate search query
     */
    public static boolean isValidSearchQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return false;
        }
        return query.trim().length() >= 1 && query.length() <= 100;
    }

    /**
     * Trim and validate string length
     */
    public static String trimAndValidate(String str, int minLength, int maxLength) {
        if (str == null) {
            return null;
        }
        String trimmed = str.trim();
        if (trimmed.length() < minLength || trimmed.length() > maxLength) {
            return null;
        }
        return trimmed;
    }
}

