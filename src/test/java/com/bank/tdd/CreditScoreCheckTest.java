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

    @ParameterizedTest(name = "TDD03: score {0} is out of range -> exception")
    @ValueSource(ints = {299, 851})
    void tdd03_scoreOutOfRange_throws(int score) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> check.isApproved(score, 400, "Verified"));

        assertEquals("Invalid credit score. Score must be between 300 and 850.", e.getMessage());
    }

    @ParameterizedTest(name = "TDD04: score {0} is on the edge of the range -> approved")
    @ValueSource(ints = {300, 850})
    void tdd04_scoreOnRangeEdge_approved(int score) {
        assertTrue(check.isApproved(score, 400, "Verified"));
    }

    @ParameterizedTest(name = "TDD05: score {0}, amount {1} -> {2}")
    @CsvSource({
            "599, 500.01, false",   // high value, just below 600
            "600, 500.01, true",    // high value, exactly 600
            "599, 500,    true"     // exactly 500 is not high value
    })
    void tdd05_highValueNeeds600(int score, double amount, boolean expected) {
        assertEquals(expected, check.isApproved(score, amount, "Verified"));
    }

    @Test
    @DisplayName("TDD06: low score on high value -> denial message")
    void tdd06_lowScore_message() {
        check.isApproved(599, 500.01, "Verified");

        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
                check.getMessage());
    }

    @Test
    @DisplayName("TDD07: old denial message is cleared by the next request")
    void tdd07_messageCleared() {
        check.isApproved(599, 500.01, "Verified");
        check.isApproved(700, 400, "Verified");

        assertEquals("", check.getMessage());
    }

    @ParameterizedTest(name = "TDD08: {0} with invalid score 200 -> rejected, no exception")
    @ValueSource(strings = {"Closed", "Suspended"})
    void tdd08_statusCheckedBeforeScore(String status) {
        assertFalse(check.isApproved(200, 400, status));
    }
}
