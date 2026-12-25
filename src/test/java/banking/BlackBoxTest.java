package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

// Section A: Black-box tests for the TA's Account (Equivalence Partitioning + Boundary Value Analysis)
// Expected results come from the SPEC (PDF + TA rules in docs/TEAM_NOTES.md), NOT from reading the code.
// Some tests are EXPECTED TO FAIL: they reveal defects in the TA's code (see DEF-xx comments).
class BlackBoxTest {

    private static final double DELTA = 0.001;
    private static final double LIMIT = 1000.0;

    // ===================== DEPOSIT =====================

    @ParameterizedTest(name = "{0}: Verified, balance 100, deposit({1}) -> {2}, balance {3}")
    @CsvSource({
            "BB01, -100,  false, 100",     // EP: negative amount (invalid)
            "BB02, -0.01, false, 100",     // BVA: just below 0
            "BB03, 0,     false, 100",     // BVA: exactly 0 (invalid)
            "BB04, 0.01,  true,  100.01",  // BVA: just above 0 (smallest valid)
            "BB05, 500,   true,  600"      // EP: normal valid amount
    })
    void deposit_amountPartitions(String id, double amount, boolean expected, double expectedBalance) {
        Account a = new Account("ACC-1001", 100, "Verified");

        assertEquals(expected, a.deposit(amount), id);
        assertEquals(expectedBalance, a.getBalance(), DELTA, id);
    }

    @ParameterizedTest(name = "{0}: status {1}, deposit(50) -> {2}")
    @CsvSource({
            "BB06, Verified,   true",
            "BB07, Suspended,  false",  // spec: Suspended is view-only -> expected to FAIL (DEF-13)
            "BB08, Closed,     false",
            "BB09, Unverified, false"   // spec: no deposits in Unverified -> expected to FAIL (DEF-01)
    })
    void deposit_statusPartitions(String id, String status, boolean expected) {
        Account a = new Account("ACC-1001", 100, status);
        double expectedBalance = expected ? 150 : 100;

        assertEquals(expected, a.deposit(50), id);
        assertEquals(expectedBalance, a.getBalance(), DELTA, id);
    }

    // ===================== WITHDRAW =====================

    @ParameterizedTest(name = "{0}: Verified, balance 100, withdraw({1}) -> {2}, balance {3}")
    @CsvSource({
            "BB10, -1,     false, 100",    // EP: negative amount
            "BB11, 0,      false, 100",    // BVA: exactly 0
            "BB12, 0.01,   true,  99.99",  // BVA: smallest valid
            "BB13, 50,     true,  50",     // EP: normal valid (PDF BB02)
            "BB14, 100,    true,  0",      // BVA: amount == balance
            "BB15, 100.01, false, 100",    // BVA: just above balance
            "BB16, 500,    false, 100"     // EP: overdraft (PDF BB03)
    })
    void withdraw_amountPartitions(String id, double amount, boolean expected, double expectedBalance) {
        Account a = new Account("ACC-1001", 100, "Verified");

        assertEquals(expected, a.withdraw(amount), id);
        assertEquals(expectedBalance, a.getBalance(), DELTA, id);
    }

    @ParameterizedTest(name = "{0}: status {1}, withdraw(50) -> {2}")
    @CsvSource({
            "BB17, Verified,   true",
            "BB18, Suspended,  false",
            "BB19, Closed,     false",
            "BB20, Unverified, false"   // spec: no withdrawals in Unverified -> expected to FAIL (DEF-01)
    })
    void withdraw_statusPartitions(String id, String status, boolean expected) {
        Account a = new Account("ACC-1001", 100, status);
        double expectedBalance = expected ? 50 : 100;

        assertEquals(expected, a.withdraw(50), id);
        assertEquals(expectedBalance, a.getBalance(), DELTA, id);
    }

    // ===================== TRANSFER ($1,000.00 limit) =====================

    @ParameterizedTest(name = "{0}: source balance 5000, transfer({1}) -> {2}")
    @CsvSource({
            "BB21, -10,     false",   // EP: negative
            "BB22, 0,       false",   // BVA: 0
            "BB23, 0.01,    true",    // BVA: smallest valid
            "BB24, 999.99,  true",    // BVA: just below limit
            "BB25, 1000.00, true",    // BVA: exactly the limit
            "BB26, 1000.01, false",   // BVA: just above limit
            "BB27, 3000,    false"    // EP: far above limit
    })
    void transfer_limitBoundaries(String id, double amount, boolean expected) {
        Account source = new Account("ACC-1001", 5000, "Verified");
        Account target = new Account("ACC-2002", 0, "Verified");

        assertEquals(expected, source.transfer(target, amount, LIMIT), id);
        assertEquals(expected ? 5000 - amount : 5000, source.getBalance(), DELTA, id);
        assertEquals(expected ? amount : 0, target.getBalance(), DELTA, id);
    }

    @ParameterizedTest(name = "{0}: source balance 300, transfer({1}) -> {2}, balances {3} / {4}")
    @CsvSource({
            "BB28, 300,    true,  0,   300",   // BVA: amount == balance
            "BB29, 300.01, false, 300, 0"      // BVA: just above balance (below limit)
    })
    void transfer_balanceBoundaries(String id, double amount, boolean expected,
                                    double expectedSource, double expectedTarget) {
        Account source = new Account("ACC-1001", 300, "Verified");
        Account target = new Account("ACC-2002", 0, "Verified");

        assertEquals(expected, source.transfer(target, amount, LIMIT), id);
        assertEquals(expectedSource, source.getBalance(), DELTA, id + " source balance");
        assertEquals(expectedTarget, target.getBalance(), DELTA, id + " target balance");
    }

    @ParameterizedTest(name = "{0}: source {1}, target {2}, transfer(100) -> {3}, balances checked")
    @CsvSource({
            "BB30, Verified,   Verified,   true",
            "BB31, Suspended,  Verified,   false",  // Transfer disabled in Suspended
            "BB32, Closed,     Verified,   false",
            "BB33, Verified,   Closed,     false",  // cannot send to a Closed account
            "BB34, Verified,   Suspended,  false",  // spec: Suspended is view-only -> expected to FAIL (DEF-06)
            "BB35, Verified,   Unverified, false",  // spec: Unverified gets no deposits -> expected to FAIL (DEF-06)
            "BB36, Unverified, Verified,   false"   // spec: Unverified can't transfer -> expected to FAIL (DEF-01)
    })
    void transfer_statusPartitions(String id, String sourceStatus, String targetStatus, boolean expected) {
        Account source = new Account("ACC-1001", 500, sourceStatus);
        Account target = new Account("ACC-2002", 0, targetStatus);

        assertEquals(expected, source.transfer(target, 100, LIMIT), id);
        // success moves exactly 100; a rejected transfer must not move any money
        assertEquals(expected ? 400 : 500, source.getBalance(), DELTA, id + " source balance");
        assertEquals(expected ? 100 : 0, target.getBalance(), DELTA, id + " target balance");
    }

    @Test
    @DisplayName("BB37: transfer to a null target -> false, balance unchanged")
    void transfer_nullTarget() {
        Account source = new Account("ACC-1001", 500, "Verified");

        assertFalse(source.transfer(null, 100, LIMIT));
        assertEquals(500, source.getBalance(), DELTA);
    }

    @Test
    @DisplayName("BB39: transfer to the same account -> rejected, balance unchanged")
    // Expected to FAIL: TA's code accepts a transfer from an account to itself (DEF-10, proposed)
    void transfer_toSameAccount() {
        Account account = new Account("ACC-1001", 500, "Verified");

        assertFalse(account.transfer(account, 100, LIMIT), "source and target are the same account");
        assertEquals(500, account.getBalance(), DELTA);
    }

    @Test
    @DisplayName("BB38: two transfers of 600 on the same day -> second must fail (daily limit)")
        // Expected to FAIL: TA's code checks the limit per transaction only (DEF-04)
    void transfer_dailyLimit() {
        Account source = new Account("ACC-1001", 5000, "Verified");
        Account target = new Account("ACC-2002", 0, "Verified");

        assertTrue(source.transfer(target, 600, LIMIT));
        assertFalse(source.transfer(target, 600, LIMIT), "600 + 600 = 1200 > $1,000 daily limit");
    }
}
