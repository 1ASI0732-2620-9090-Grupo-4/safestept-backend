package com.safestep.platform.experimentation.application.internal.domainservices;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserKeyServiceTest {

    private final UserKeyService service = new UserKeyService("test-salt");

    @Test
    @DisplayName("The key is stable, short and does not reveal the username")
    void keyIsPseudonymous() {
        var key = service.keyFor("ana.torres");
        assertEquals(key, service.keyFor("ana.torres"));
        assertEquals(16, key.length());
        assertFalse(key.contains("ana"));
    }

    @Test
    @DisplayName("Different users and different salts give different keys")
    void keysDiffer() {
        assertNotEquals(service.keyFor("ana.torres"), service.keyFor("luis.perez"));
        assertNotEquals(service.keyFor("ana.torres"), new UserKeyService("other").keyFor("ana.torres"));
    }
}
