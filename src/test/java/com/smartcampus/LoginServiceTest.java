
package com.smartcampus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginServiceTest {

    private final LoginService service = new LoginService();

    @Test
    void acceptsNonEmptyCredentials() {
        assertTrue(service.authenticate("fane", "secret123"));
    }

    @Test
    void rejectsEmptyCredentials() {
        assertFalse(service.authenticate("", "secret123"));
        assertFalse(service.authenticate("fane", ""));
    }

    @Test
    void rejectsWhitespaceOnlyCredentials() {
        assertFalse(service.authenticate("   ", "secret123"));
        assertFalse(service.authenticate("fane", "   "));
    }

    @Test
    void rejectsNullCredentials() {
        assertFalse(service.authenticate(null, "secret123"));
        assertFalse(service.authenticate("fane", null));
    }
}
