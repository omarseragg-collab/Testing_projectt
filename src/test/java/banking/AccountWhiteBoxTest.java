package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// White-box tests for the TA's Account (deposit / withdraw)
// deposit:  V(G) = 3 -> D1..D3 (same code as the PDF version)
// withdraw: TA's version has an extra "amount <= 0" check -> 4 decisions, V(G) = 5
//           W1..W4 carried over from the PDF version, W5 still to add (amount <= 0 = T)
class AccountWhiteBoxTest {

    private static final double DELTA = 0.001;

    // ---------- deposit ----------

    @Test
    @DisplayName("D1: Closed account, deposit 500 -> rejected, balance stays 100")
    // start -> Closed?(T) -> return false -> exit
    void d1_closedAccount_depositRejected() {
        Account a = new Account("ACC-1001", 100, "Closed");

        boolean result = a.deposit(500);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("D2: Verified account, deposit -5 -> rejected, balance stays 100")
    // start -> Closed?(F) -> amount<=0?(T) -> return false -> exit
    void d2_negativeAmount_depositRejected() {
        Account a = new Account("ACC-1001", 100, "Verified");

        boolean result = a.deposit(-5);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("D3: Verified account, deposit 500 -> accepted, balance 600")
    // start -> Closed?(F) -> amount<=0?(F) -> balance+=amount -> return true -> exit
    void d3_validDeposit_accepted() {
        Account a = new Account("ACC-1001", 100, "Verified");

        boolean result = a.deposit(500);

        assertTrue(result);
        assertEquals(600, a.getBalance(), DELTA);
    }

    // ---------- withdraw ----------

    @Test
    @DisplayName("W1: Closed account, withdraw 50 -> rejected, balance stays 100")
    // start -> Closed?(T) -> return false #1 -> exit
    void w1_closedAccount_withdrawRejected() {
        Account a = new Account("ACC-1001", 100, "Closed");

        boolean result = a.withdraw(50);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("W2: Suspended account, withdraw 30 -> rejected, balance stays 100")
    // start -> Closed?(F) -> Suspended?(T) -> return false #1 -> exit
    void w2_suspendedAccount_withdrawRejected() {
        Account a = new Account("ACC-1001", 100, "Suspended");

        boolean result = a.withdraw(30);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("W3: Verified account, withdraw 200 > balance -> rejected, balance stays 100")
    // start -> Closed?(F) -> Suspended?(F) -> amount<=0?(F) -> amount>balance?(T) -> return false #2 -> exit
    void w3_overdraft_withdrawRejected() {
        Account a = new Account("ACC-1001", 100, "Verified");

        boolean result = a.withdraw(200);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("W4: Verified account, withdraw 70 -> accepted, balance 30")
    // start -> Closed?(F) -> Suspended?(F) -> amount<=0?(F) -> amount>balance?(F) -> balance-=amount -> return true -> exit
    void w4_validWithdraw_accepted() {
        Account a = new Account("ACC-1001", 100, "Verified");

        boolean result = a.withdraw(70);

        assertTrue(result);
        assertEquals(30, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("W5: Verified account, withdraw -5 -> rejected, balance 100")
        // start -> Closed?(F) -> Suspended?(F) -> amount<=0?(T)-> return false -> exit
    void w5_Withdraw_rejected() {
        Account a = new Account("ACC-1001", 100, "Verified");

        boolean result = a.withdraw(-5);

        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }
}
