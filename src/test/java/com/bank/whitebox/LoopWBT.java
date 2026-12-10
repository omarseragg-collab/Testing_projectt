package com.bank.whitebox;

import com.bank.model.Account;
import com.bank.service.TransactionProcessor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// White-box tests for TransactionProcessor.processWithdrawals
// CFG: N = 16, E = 20, V(G) = 6 -> basis paths P1..P6, then loop tests L0..Lb+
public class LoopWBT {

    private static final double DELTA = 0.001;

    private Account verifiedAccount(double balance) {
        Account a = new Account(balance);
        a.verify();
        return a;
    }

    // basis paths

    @Test
    @DisplayName("P1: null account -> 0")
    // 1-2(T)-4-16
    void P1() {
        double[] amounts = {300};
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(null, amounts);

        assertEquals(0, result);
    }

    @Test
    @DisplayName("P2: empty array, loop never entered")
    // 1-2(F)-3(F)-5-6-7-8(F)-15-16
    void P2() {
        double[] amounts = {};
        Account a = verifiedAccount(700);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(0, result);
        assertEquals(700, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("P3: first amount over the daily limit -> break")
    // 1-2(F)-3(F)-5-6-7-8(T)-9(T)-11-15-16
    void P3() {
        double[] amounts = {5005};
        Account a = verifiedAccount(6000);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(0, result);
        assertEquals(6000, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("P4: one withdrawal ok, second breaks on the limit")
    // 1-2(F)-3(F)-5-6-7-8(T)-9(F)-10(T)-12-13-14-8(T)-9(T)-11-15-16
    void P4() {
        double[] amounts = {300, 4900};
        Account a = verifiedAccount(7000);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(1, result);
        assertEquals(6700, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("P5: withdrawal rejected (more than balance)")
    // 1-2(F)-3(F)-5-6-7-8(T)-9(F)-10(F)-14-8(F)-15-16
    void P5() {
        double[] amounts = {400};
        Account a = verifiedAccount(300);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(0, result);
        assertEquals(300, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("P6: null amounts -> 0")
    // 1-2(F)-3(T)-4-16
    void P6() {
        double[] amounts = null;
        Account a = verifiedAccount(800);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(0, result);
        assertEquals(800, a.getBalance(), DELTA);
    }

    //  loop testing

    @Test
    @DisplayName("L0: 0 iterations")
    // same route as P2
    void L0() {
        double[] amounts = {};
        Account a = verifiedAccount(10000);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(0, result);
        assertEquals(10000, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("L1: 1 iteration")
    void L1() {
        double[] amounts = {200};
        Account a = verifiedAccount(10000);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(1, result);
        assertEquals(9800, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("L2: 2 iterations, total carried over")
    void L2() {
        double[] amounts = {200, 300};
        Account a = verifiedAccount(10000);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(2, result);
        assertEquals(9500, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("Lm: 4 iterations")
    void Lm() {
        double[] amounts = {200, 300, 300, 100};
        Account a = verifiedAccount(10000);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(4, result);
        assertEquals(9100, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("Lb-: total 4999, just under the limit")
    void Lbunderboundary() {
        double[] amounts = {2000, 2999};
        Account a = verifiedAccount(10000);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(2, result);
        assertEquals(5001, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("Lb: total exactly 5000, still allowed")
    void Lbatboundary() {
        double[] amounts = {2000, 3000};
        Account a = verifiedAccount(10000);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(2, result);
        assertEquals(5000, a.getBalance(), DELTA);
    }

    @Test
    @DisplayName("Lb+: total would be 5001 -> second one breaks")
    void Lboverboundary() {
        double[] amounts = {2000, 3001};
        Account a = verifiedAccount(10000);
        TransactionProcessor processor = new TransactionProcessor();

        int result = processor.processWithdrawals(a, amounts);

        assertEquals(1, result);
        assertEquals(8000, a.getBalance(), DELTA);
    }
}
