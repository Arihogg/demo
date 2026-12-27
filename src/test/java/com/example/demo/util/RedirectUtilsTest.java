package com.example.demo.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RedirectUtilsTest {

    @Test
    void acceptsLocalGamePaths() {
        assertTrue(RedirectUtils.isSafeLocal("/games/elden-ring"));
        assertTrue(RedirectUtils.isSafeLocal("/games/elden-ring#comments"));
        assertTrue(RedirectUtils.isSafeLocal("/games?genre=rpg"));
        assertEquals("/games/elden-ring", RedirectUtils.safeLocal("/games/elden-ring", "/"));
    }

    @Test
    void rejectsExternalAndAccountRedirects() {
        assertFalse(RedirectUtils.isSafeLocal("https://evil.example"));
        assertFalse(RedirectUtils.isSafeLocal("//evil.example"));
        assertFalse(RedirectUtils.isSafeLocal("/\\evil.example"));
        assertFalse(RedirectUtils.isSafeLocal("/login"));
        assertFalse(RedirectUtils.isSafeLocal("/register"));
        assertFalse(RedirectUtils.isSafeLocal(null));
        assertEquals("/", RedirectUtils.safeLocal("//evil.example", "/"));
    }
}
