package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// White-box tests for TransactionProcessor.validateTransactionMetrics (TA's code)
// CFG: N = 13, E = 18, V(G) = 7 -> basis paths T1..T7, plus boundary extras B1..B4
// balance is 1000 everywhere: the method never reads it
class TransactionProcessorWhiteBoxTest {

    private static final double BALANCE = 1000;

    // ---------- basis paths ----------

    @Test
    @DisplayName("T1: Closed account -> false")
    // 1-2(T)-3-13
    void t1_closedAccount_rejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(50, BALANCE, "Closed", 700));
    }

    @Test
    @DisplayName("T2: Verified, amount -10 -> false")
    // 1-2(F)-4(T)-5-13
    void t2_negativeAmount_rejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(-10, BALANCE, "Verified", 700));
    }

    @Test
    @DisplayName("T3: Suspended, amount 150 > 100 -> false")
    // 1-2(F)-4(F)-6(T)-7(T)-8-13
    void t3_suspendedLargeAmount_rejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(150, BALANCE, "Suspended", 700));
    }

    @Test
    @DisplayName("T4: Suspended, amount 50 <= 100 -> true")
    // 1-2(F)-4(F)-6(T)-7(F)-9(F)-12-13
    void t4_suspendedSmallAmount_accepted() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(50, BALANCE, "Suspended", 700));
    }

    @Test
    @DisplayName("T5: Verified, score 700 -> true")
    // 1-2(F)-4(F)-6(F)-9(F)-12-13
    void t5_goodScore_accepted() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(300, BALANCE, "Verified", 700));
    }

    @Test
    @DisplayName("T6: Verified, score 550, amount 600 > 500 -> false")
    // 1-2(F)-4(F)-6(F)-9(T)-10(T)-11-13
    void t6_lowScoreLargeAmount_rejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(600, BALANCE, "Verified", 550));
    }

    @Test
    @DisplayName("T7: Verified, score 550, amount 300 <= 500 -> true")
    // 1-2(F)-4(F)-6(F)-9(T)-10(F)-12-13
    void t7_lowScoreSmallAmount_accepted() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(300, BALANCE, "Verified", 550));
    }

    // ---------- boundary extras (catch > vs >= mutants) ----------

    @Test
    @DisplayName("B1: Suspended, amount exactly 100 -> true")
    void b1_suspendedAmountAt100_accepted() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(100, BALANCE, "Suspended", 700));
    }

    @Test
    @DisplayName("B2: Verified, score 599, amount 501 -> false")
    void b2_scoreJustUnder600_rejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(501, BALANCE, "Verified", 599));
    }

    @Test
    @DisplayName("B3: Verified, score 550, amount exactly 500 -> true")
    void b3_lowScoreAmountAt500_accepted() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(500, BALANCE, "Verified", 550));
    }

    @Test
    @DisplayName("B4: Verified, score exactly 600, amount 600 -> true")
    void b4_scoreAt600_accepted() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(600, BALANCE, "Verified", 600));
    }
}
