package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// White-box tests for AccountService.findAccount (TA's loop)
// CFG: N = 7, E = 8, V(G) = 3 -> basis paths F1..F3, then loop tests
// Nodes: 1 start, 2 more accounts?, 3 acc = next, 4 number matches?, 5 return acc, 6 return null, 7 exit
class AccountServiceWhiteBoxTest {

    // ---------- basis paths ----------

    @Test
    @DisplayName("F1: empty list -> null (loop never entered)")
    // 1-2(F)-6-7
    void f1_emptyList_returnsNull() {
        AccountService service = new AccountService();

        Account result = service.findAccount("ACC-1001");

        assertNull(result);
    }

    @Test
    @DisplayName("F2: one account, number matches -> returns it")
    // 1-2(T)-3-4(T)-5-7
    void f2_oneAccount_found() {
        AccountService service = new AccountService();
        Account a1 = new Account("ACC-1001", 100, "Verified");
        service.addAccount(a1);
        Account result = service.findAccount("ACC-1001");

        assertSame(a1, result);
    }

    @Test
    @DisplayName("F3: one account, no match -> null")
    // 1-2(T)-3-4(F)-2(F)-6-7
    void f3_oneAccount_notFound() {
        AccountService service = new AccountService();
        Account a1 = new Account("ACC-1001", 100, "Verified");
        service.addAccount(a1);
        Account result = service.findAccount("ACC-1551");

        assertNull(result);
    }

    // loop testing (3 accounts: ACC-1001, ACC-1002, ACC-1003)

    @Test
    @DisplayName("Lm-first: found on the 1st iteration")
    void lmFirst_foundFirst() {
        AccountService service = new AccountService();
        Account a1 = new Account("ACC-1001", 100, "Verified");
        Account a2 = new Account("ACC-1002", 100, "Verified");
        Account a3 = new Account("ACC-1003", 100, "Verified");
        service.addAccount(a1);
        service.addAccount(a2);
        service.addAccount(a3);

        Account result = service.findAccount("ACC-1001");

        assertSame(a1, result);
    }

    @Test
    @DisplayName("Lm-middle: found on the 2nd iteration")
    void lmMiddle_foundMiddle() {
        AccountService service = new AccountService();
        Account a1 = new Account("ACC-1001", 100, "Verified");
        Account a2 = new Account("ACC-1002", 100, "Verified");
        Account a3 = new Account("ACC-1003", 100, "Verified");
        service.addAccount(a1);
        service.addAccount(a2);
        service.addAccount(a3);

        Account result = service.findAccount("ACC-1002");

        assertSame(a2,result);
    }

    @Test
    @DisplayName("Lm-last: found on the 3rd (last) iteration")
    void lmLast_foundLast() {
        AccountService service = new AccountService();
        Account a1 = new Account("ACC-1001", 100, "Verified");
        Account a2 = new Account("ACC-1002", 100, "Verified");
        Account a3 = new Account("ACC-1003", 100, "Verified");

        service.addAccount(a1);
        service.addAccount(a2);
        service.addAccount(a3);

        Account result = service.findAccount("ACC-1003");

        assertSame(a3,result);
    }

    @Test
    @DisplayName("Lm-miss: 3 iterations, no match -> null")
    void lmMiss_notFound() {
        AccountService service = new AccountService();
        Account a1 = new Account("ACC-1001", 100, "Verified");
        Account a2 = new Account("ACC-1002", 100, "Verified");
        Account a3 = new Account("ACC-1003", 100, "Verified");

        service.addAccount(a1);
        service.addAccount(a2);
        service.addAccount(a3);

        Account result = service.findAccount("ACC-1203");

        assertNull(result);
    }

    @Test
    @DisplayName("L-dup: two accounts with the same number -> first one returned")
    void lDup_returnsFirstMatch() {
        AccountService service = new AccountService();
        Account a1 = new Account("ACC-1001", 100, "Verified");
        Account a2 = new Account("ACC-1001", 100, "Verified");
        Account a3 = new Account("ACC-1003", 100, "Verified");

        service.addAccount(a1);
        service.addAccount(a2);
        service.addAccount(a3);

        Account result = service.findAccount("ACC-1001");

        assertSame(a1,result);
    }

    @Test
    @DisplayName("L-null: account with null number in the list -> NullPointerException (defect)")
    void lNull_nullAccountNumber_crashes() {
        AccountService service = new AccountService();
        Account broken = new Account(null, 100, "Verified");
        Account a2 = new Account("ACC-1002", 100, "Verified");
        service.addAccount(broken);
        service.addAccount(a2);

        // a2 is valid, but the search crashes on the broken account before reaching it
        assertThrows(NullPointerException.class, () -> service.findAccount("ACC-1002"));
    }
}
