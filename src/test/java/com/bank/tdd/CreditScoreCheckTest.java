package com.bank.tdd;

import com.bank.service.CreditScoreCheck;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CreditScoreCheckTest {

    private final CreditScoreCheck check = new CreditScoreCheck();

    @Test
    @DisplayName("TDD01: Verified, score 700, amount 400 -> approved")
    void tdd01_verifiedLowAmount_approved() {
        assertTrue(check.isApproved(700, 400, "Verified"));
    }

    @ParameterizedTest(name = "TDD02: {0}, score 700, amount 400 -> rejected")
    @ValueSource(strings = {"Closed", "Suspended", "Unverified"})
    void tdd02_notVerified_rejected(String status) {
        assertFalse(check.isApproved(700, 400, status));
    }
}
