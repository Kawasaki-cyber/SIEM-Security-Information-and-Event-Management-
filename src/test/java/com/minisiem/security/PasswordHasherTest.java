package com.minisiem.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    @Test
    void correctPasswordIsAccepted() {
        String stored = PasswordHasher.hash("Secret123!".toCharArray());
        assertTrue(PasswordHasher.verify("Secret123!".toCharArray(), stored));
    }

    @Test
    void wrongPasswordIsRejected() {
        String stored = PasswordHasher.hash("Secret123!".toCharArray());
        assertFalse(PasswordHasher.verify("secret123!".toCharArray(), stored));
    }

    @Test
    void samePasswordGivesDifferentHashes() {
        String h1 = PasswordHasher.hash("same".toCharArray());
        String h2 = PasswordHasher.hash("same".toCharArray());
        assertNotEquals(h1, h2);
        assertTrue(PasswordHasher.verify("same".toCharArray(), h1));
        assertTrue(PasswordHasher.verify("same".toCharArray(), h2));
    }

    @Test
    void storedFormatIsIterationsSaltHash() {
        String[] parts = PasswordHasher.hash("x".toCharArray()).split(":");
        assertEquals(3, parts.length);
        assertEquals("600000", parts[0]);
    }

    @Test
    void malformedStoredValueIsRejectedWithoutException() {
        char[] pwd = "x".toCharArray();
        assertFalse(PasswordHasher.verify(pwd, ""));
        assertFalse(PasswordHasher.verify(pwd, "garbage"));
        assertFalse(PasswordHasher.verify(pwd, "abc:!!:!!"));
        assertFalse(PasswordHasher.verify(pwd, null));
    }
}