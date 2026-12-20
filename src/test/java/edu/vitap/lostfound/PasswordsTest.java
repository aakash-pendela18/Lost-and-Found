package edu.vitap.lostfound;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordsTest {
    @Test
    void passwordMustMatchBothTextAndSalt() {
        byte[] salt = Passwords.salt();
        char[] password = "sample for a test".toCharArray();
        byte[] saved = Passwords.hash(password, salt);
        assertTrue(Passwords.matches(password, salt, saved));
        assertFalse(Passwords.matches("wrong".toCharArray(), salt, saved));
        assertFalse(Passwords.matches(password, Passwords.salt(), saved));
    }
}
