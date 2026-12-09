package com.nova.utilities;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cryptographically strong password generator backed by SecureRandom.
 */
public final class PasswordGenerator {

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordGenerator() {
    }

    public static String generate(int length,
                                  boolean includeUpper,
                                  boolean includeLower,
                                  boolean includeDigits,
                                  boolean includeSpecial) {
        if (length < 4 || length > 128) {
            throw new IllegalArgumentException("Password length must be between 4 and 128 characters.");
        }

        List<String> enabledPools = new ArrayList<>();
        StringBuilder fullPool = new StringBuilder();

        if (includeUpper) {
            enabledPools.add(UPPER);
            fullPool.append(UPPER);
        }
        if (includeLower) {
            enabledPools.add(LOWER);
            fullPool.append(LOWER);
        }
        if (includeDigits) {
            enabledPools.add(DIGITS);
            fullPool.append(DIGITS);
        }
        if (includeSpecial) {
            enabledPools.add(SPECIAL);
            fullPool.append(SPECIAL);
        }

        if (enabledPools.isEmpty()) {
            throw new IllegalArgumentException("Select at least one character type.");
        }

        List<Character> chars = new ArrayList<>(length);
        // Ensure at least one character from each enabled pool
        for (String pool : enabledPools) {
            if (chars.size() < length) {
                chars.add(pool.charAt(SECURE_RANDOM.nextInt(pool.length())));
            }
        }

        String combined = fullPool.toString();
        while (chars.size() < length) {
            chars.add(combined.charAt(SECURE_RANDOM.nextInt(combined.length())));
        }

        Collections.shuffle(chars, SECURE_RANDOM);

        StringBuilder result = new StringBuilder(length);
        for (Character c : chars) {
            result.append(c);
        }
        return result.toString();
    }

    public static String evaluateStrength(String password) {
        if (password == null || password.isEmpty()) {
            return "None";
        }
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        if (password.length() >= 16) score++;
        if (password.chars().anyMatch(Character::isUpperCase)) score++;
        if (password.chars().anyMatch(Character::isLowerCase)) score++;
        if (password.chars().anyMatch(Character::isDigit)) score++;
        if (password.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch))) score++;

        if (score >= 6) return "Very Strong";
        if (score >= 5) return "Strong";
        if (score >= 3) return "Moderate";
        return "Weak";
    }
}
