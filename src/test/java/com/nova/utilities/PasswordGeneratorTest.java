package com.nova.utilities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordGeneratorTest {

    @Test
    void generatesRequestedLengthAndCharacterSets() {
        String pwd = PasswordGenerator.generate(20, true, true, true, true);
        assertEquals(20, pwd.length());
        assertTrue(pwd.chars().anyMatch(Character::isUpperCase));
        assertTrue(pwd.chars().anyMatch(Character::isLowerCase));
        assertTrue(pwd.chars().anyMatch(Character::isDigit));
        assertTrue(pwd.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch)));
        assertEquals("Very Strong", PasswordGenerator.evaluateStrength(pwd));
    }

    @Test
    void validatesInvalidLengthOrEmptyPools() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordGenerator.generate(3, true, true, true, true));
        assertThrows(IllegalArgumentException.class,
                () -> PasswordGenerator.generate(12, false, false, false, false));
    }
}
