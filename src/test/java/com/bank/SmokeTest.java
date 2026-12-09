package com.bank;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Smoke test: checks only that the test toolchain (Maven + JUnit 5 + Surefire) works.
 * If this fails, the problem is the setup, not the code under test.
 */
class SmokeTest {

    @Test
    void toolchainWorks() {
        assertTrue(true, "JUnit 5 is running");
    }
}
