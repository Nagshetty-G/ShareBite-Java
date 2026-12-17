package com.sharebite.util;

import com.sharebite.exception.InvalidInputException;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Centralized input validation throwing InvalidInputException on bad input.
 */
public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-\\s]{7,15}$");

    private ValidationUtil() {}

    public static void requireNonBlank(String value, String fieldName) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " is required.");
        }
    }

    public static void validateEmail(String email) throws InvalidInputException {
        requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new InvalidInputException("Please enter a valid email address.");
        }
    }

    public static void validatePhone(String phone) throws InvalidInputException {
        requireNonBlank(phone, "Phone number");
        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new InvalidInputException("Phone number must be 7-15 digits.");
        }
    }

    public static void validatePassword(String password) throws InvalidInputException {
        requireNonBlank(password, "Password");
        if (password.length() < 6) {
            throw new InvalidInputException("Password must be at least 6 characters.");
        }
    }

    public static int parsePositiveInt(String text, String fieldName, int max) throws InvalidInputException {
        requireNonBlank(text, fieldName);
        try {
            int val = Integer.parseInt(text.trim());
            if (val <= 0 || val > max) {
                throw new InvalidInputException(fieldName + " must be between 1 and " + max + ".");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a valid whole number.");
        }
    }

    public static double parseCoordinate(String text, String fieldName, double min, double max)
            throws InvalidInputException {
        requireNonBlank(text, fieldName);
        try {
            double val = Double.parseDouble(text.trim());
            if (val < min || val > max) {
                throw new InvalidInputException(fieldName + " must be between " + min + " and " + max + ".");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a valid decimal number.");
        }
    }

    public static void validateBestBefore(LocalDateTime prepared, LocalDateTime bestBefore)
            throws InvalidInputException {
        if (bestBefore == null || !bestBefore.isAfter(LocalDateTime.now())) {
            throw new InvalidInputException("Best-before time must be in the future.");
        }
        if (prepared != null && !bestBefore.isAfter(prepared)) {
            throw new InvalidInputException("Best-before time must be after prepared time.");
        }
    }
}
