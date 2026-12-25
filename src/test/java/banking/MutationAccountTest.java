package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MutationAccountTest {

    private static final double DELTA = 0.001;

    @Test
    @DisplayName("MT1: deposit 0 -> rejected (kills M2: <= changed to <)")
    void mt1_depositZero_rejected() {
        Account a = new Account("ACC-1001", 100, "Verified");

        assertFalse(a.deposit(0));
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("MT2: withdraw 0 -> rejected (kills M6: <= changed to <)")
    void mt2_withdrawZero_rejected() {
        Account a = new Account("ACC-1001", 100, "Verified");

        assertFalse(a.withdraw(0));
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("MT3: withdraw the whole balance -> accepted, balance 0 (kills M7: > changed to >=)")
    void mt3_withdrawAll_accepted() {
        Account a = new Account("ACC-1001", 100, "Verified");

        assertTrue(a.withdraw(100));
        assertEquals(0, a.getBalance(), DELTA);
    }
}
