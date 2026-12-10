package com.bank.whitebox;

import com.bank.original.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * White-box tests for the ORIGINAL Account (basis paths from the CFGs).
 *
 * deposit  CFG: N = 7, E = 8, V(G) = 3  -> paths D1..D3
 * withdraw CFG: N = 9, E = 11, V(G) = 4 -> paths W1..W4
 * (100% branch coverage).
 */
class OriginalAccountWhiteBoxTest {

    private static final double DELTA = 0.001;

    // deposit

    @Test
    @DisplayName("D1: Closed account, deposit 500 -> rejected, balance stays 100")
    // Path D1: start -> Closed?(T) -> return false -> exit
    // Branches: Closed? = T
    void d1_closedAccount_depositRejected() {
        // Arrange
        Account a = new Account(100, "Closed");
        // Act
        boolean result = a.deposit(500);
        // Assert
        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("D2: Verified account, deposit -5 -> rejected, balance stays 100")
    // Path D2: start -> Closed?(F) -> amount<=0?(T) -> return false -> exit
    // Branches: Closed? = F, amount<=0 = T
    void d2_negativeAmount_depositRejected() {
        Account a = new Account(100, "Verified");
        boolean result = a.deposit(-5);
        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("D3: Verified account, deposit 500 -> accepted, balance 600")
    // Path D3: start -> Closed?(F) -> amount<=0?(F) -> balance+=amount -> return true -> exit
    // Branches: Closed? = F, amount<=0 = F
    void d3_validDeposit_accepted() {
        Account a = new Account(100, "Verified");
        boolean result = a.deposit(500);
        assertTrue(result);
        assertEquals(600, a.getBalance(), DELTA);
    }

    // withdraw

    @Test
    @DisplayName("W1: Closed account, withdraw 50 -> rejected, balance stays 100")
    // Path W1: start -> Closed?(T) -> return false #1 -> exit
    // Branches: Closed? = T
    void w1_closedAccount_withdrawRejected() {
        Account a = new Account(100, "Closed");
        boolean result = a.withdraw(50);
        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("W2: Suspended account, withdraw 30 -> rejected, balance stays 100")
    // Path W2: start -> Closed?(F) -> Suspended?(T) -> return false #1 -> exit
    // Branches: Closed? = F, Suspended? = T
    void w2_suspendedAccount_withdrawRejected() {
        Account a = new Account(100, "Suspended");
        boolean result = a.withdraw(30);
        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("W3: Verified account, withdraw 200 > balance -> rejected, balance stays 100")
    // Path W3: start -> Closed?(F) -> Suspended?(F) -> amount>balance?(T) -> return false #2 -> exit
    // Branches: Closed? = F, Suspended? = F, amount>balance = T
    void w3_overdraft_withdrawRejected() {
        Account a = new Account(100, "Verified");
        boolean result = a.withdraw(200);
        assertFalse(result);
        assertEquals(100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("W4: Verified account, withdraw 70 -> accepted, balance 30")
    // Path W4: start -> Closed?(F) -> Suspended?(F) -> amount>balance?(F) -> balance-=amount -> return true -> exit
    // Branches: Closed? = F, Suspended? = F, amount>balance = F
    void w4_validWithdraw_accepted() {
        Account a = new Account(100, "Verified");
        boolean result = a.withdraw(70);
        assertTrue(result);
        assertEquals(30, a.getBalance(), DELTA);
    }
}
