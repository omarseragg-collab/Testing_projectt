package banking;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StateOperationTest {

    private static final double DELTA = 0.001;
    private static final double LIMIT = 1000;

    @Disabled("DEF-01: deposit is allowed while Unverified")
    @Test
    @DisplayName("SO01: Unverified, deposit 50 -> rejected, balance 100")
    void so01_unverified_deposit() {
        Account a = new Account("ACC-1001", 100, "Unverified");

        boolean result = a.deposit(50);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Disabled("DEF-01: withdraw is allowed while Unverified")
    @Test
    @DisplayName("SO02: Unverified, withdraw 50 -> rejected, balance 100")
    void so02_unverified_withdraw() {
        Account a = new Account("ACC-1001", 100, "Unverified");

        boolean result = a.withdraw(50);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Disabled("DEF-01: transfer is allowed while Unverified")
    @Test
    @DisplayName("SO03: Unverified, transfer 50 -> rejected, balance 100")
    void so03_unverified_transfer() {
        Account a = new Account("ACC-1001", 100, "Unverified");
        Account target = new Account("ACC-2002", 0, "Verified");

        boolean result = a.transfer(target, 50, LIMIT);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
        assertEquals(0, target.getBalance(), DELTA);
    }

    @Test
    @DisplayName("SO04: Verified, deposit 50 -> accepted, balance 150")
    void so04_verified_deposit() {
        Account a = new Account("ACC-1001", 100, "Verified");

        boolean result = a.deposit(50);

        assertTrue(result);
        assertEquals(150, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("SO05: Verified, withdraw 50 -> accepted, balance 50")
    void so05_verified_withdraw() {
        Account a = new Account("ACC-1001", 100, "Verified");

        boolean result = a.withdraw(50);

        assertTrue(result);
        assertEquals(50, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("SO06: Verified, transfer 50 -> accepted, balance 50")
    void so06_verified_transfer() {
        Account a = new Account("ACC-1001", 100, "Verified");
        Account target = new Account("ACC-2002", 0, "Verified");

        boolean result = a.transfer(target, 50, LIMIT);

        assertTrue(result);
        assertEquals(50, a.getBalance(), DELTA);
        assertEquals(50, target.getBalance(), DELTA);
    }

    @Disabled("DEF-13: deposit is allowed while Suspended")
    @Test
    @DisplayName("SO07: Suspended, deposit 50 -> rejected, balance 100")
    void so07_suspended_deposit() {
        Account a = new Account("ACC-1001", 100, "Suspended");

        boolean result = a.deposit(50);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("SO08: Suspended, withdraw 50 -> rejected, balance 100")
    void so08_suspended_withdraw() {
        Account a = new Account("ACC-1001", 100, "Suspended");

        boolean result = a.withdraw(50);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("SO09: Suspended, transfer 50 -> rejected, balance 100")
    void so09_suspended_transfer() {
        Account a = new Account("ACC-1001", 100, "Suspended");
        Account target = new Account("ACC-2002", 0, "Verified");

        boolean result = a.transfer(target, 50, LIMIT);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
        assertEquals(0, target.getBalance(), DELTA);
    }

    @Test
    @DisplayName("SO10: Closed, deposit 50 -> rejected, balance 100")
    void so10_closed_deposit() {
        Account a = new Account("ACC-1001", 100, "Closed");

        boolean result = a.deposit(50);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("SO11: Closed, withdraw 50 -> rejected, balance 100")
    void so11_closed_withdraw() {
        Account a = new Account("ACC-1001", 100, "Closed");

        boolean result = a.withdraw(50);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("SO12: Closed, transfer 50 -> rejected, balance 100")
    void so12_closed_transfer() {
        Account a = new Account("ACC-1001", 100, "Closed");
        Account target = new Account("ACC-2002", 0, "Verified");

        boolean result = a.transfer(target, 50, LIMIT);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
        assertEquals(0, target.getBalance(), DELTA);
    }
}
