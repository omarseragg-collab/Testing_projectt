package banking;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StateTransitionTest {

    @Test
    @DisplayName("ST01: Unverified + AdminVerify -> Verified")
    void st01_unverified_AdminVerify() {
        Account a = new Account("ACC-1001", 100, "Unverified");

        a.updateStatus("Verify");

        assertEquals("Verified", a.getStatus());
    }

    @Test
    @DisplayName("ST02: Unverified + AdminReject -> Closed")
    void st02_unverified_AdminReject() {
        Account a = new Account("ACC-1001", 100, "Unverified");

        a.updateStatus("AdminAction");

        assertEquals("Closed", a.getStatus());
    }

    @Test
    @DisplayName("ST03: Unverified + Violation -> illegal, stays Unverified")
    void st03_unverified_Violation() {
        Account a = new Account("ACC-1001", 100, "Unverified");

        a.updateStatus("Violation");

        assertEquals("Unverified", a.getStatus());
    }

    @Disabled("DEF-03: AdminAction closes the account from any state")
    @Test
    @DisplayName("ST04: Unverified + AdminClose -> illegal, stays Unverified")
    void st04_unverified_AdminClose() {
        Account a = new Account("ACC-1001", 100, "Unverified");

        a.updateStatus("AdminAction");

        assertEquals("Unverified", a.getStatus());
    }

    @Test
    @DisplayName("ST05: Unverified + Appeal -> illegal, stays Unverified")
    void st05_unverified_Appeal() {
        Account a = new Account("ACC-1001", 100, "Unverified");

        a.updateStatus("Appeal");

        assertEquals("Unverified", a.getStatus());
    }

    @Test
    @DisplayName("ST06: Verified + AdminVerify -> illegal, stays Verified")
    void st06_verified_AdminVerify() {
        Account a = new Account("ACC-1001", 100, "Verified");

        a.updateStatus("Verify");

        assertEquals("Verified", a.getStatus());
    }

    @Disabled("DEF-03: AdminAction closes the account from any state")
    @Test
    @DisplayName("ST07: Verified + AdminReject -> illegal, stays Verified")
    void st07_verified_AdminReject() {
        Account a = new Account("ACC-1001", 100, "Verified");

        a.updateStatus("AdminAction");

        assertEquals("Verified", a.getStatus());
    }

    @Test
    @DisplayName("ST08: Verified + Violation -> Suspended")
    void st08_verified_Violation() {
        Account a = new Account("ACC-1001", 100, "Verified");

        a.updateStatus("Violation");

        assertEquals("Suspended", a.getStatus());
    }

    @Test
    @DisplayName("ST09: Verified + AdminClose -> Closed")
    void st09_verified_AdminClose() {
        Account a = new Account("ACC-1001", 100, "Verified");

        a.updateStatus("AdminAction");

        assertEquals("Closed", a.getStatus());
    }

    @Test
    @DisplayName("ST10: Verified + Appeal -> illegal, stays Verified")
    void st10_verified_Appeal() {
        Account a = new Account("ACC-1001", 100, "Verified");

        a.updateStatus("Appeal");

        assertEquals("Verified", a.getStatus());
    }

    @Test
    @DisplayName("ST11: Suspended + AdminVerify -> illegal, stays Suspended")
    void st11_suspended_AdminVerify() {
        Account a = new Account("ACC-1001", 100, "Suspended");

        a.updateStatus("Verify");

        assertEquals("Suspended", a.getStatus());
    }

    @Disabled("DEF-03: AdminAction closes the account from any state")
    @Test
    @DisplayName("ST12: Suspended + AdminReject -> illegal, stays Suspended")
    void st12_suspended_AdminReject() {
        Account a = new Account("ACC-1001", 100, "Suspended");

        a.updateStatus("AdminAction");

        assertEquals("Suspended", a.getStatus());
    }

    @Test
    @DisplayName("ST13: Suspended + Violation -> illegal, stays Suspended")
    void st13_suspended_Violation() {
        Account a = new Account("ACC-1001", 100, "Suspended");

        a.updateStatus("Violation");

        assertEquals("Suspended", a.getStatus());
    }

    @Test
    @DisplayName("ST14: Suspended + AdminClose -> Closed")
    void st14_suspended_AdminClose() {
        Account a = new Account("ACC-1001", 100, "Suspended");

        a.updateStatus("AdminAction");

        assertEquals("Closed", a.getStatus());
    }

    @Test
    @DisplayName("ST15: Suspended + Appeal -> Verified")
    void st15_suspended_Appeal() {
        Account a = new Account("ACC-1001", 100, "Suspended");

        a.updateStatus("Appeal");

        assertEquals("Verified", a.getStatus());
    }

    @Test
    @DisplayName("ST16: Closed + AdminVerify -> illegal, stays Closed")
    void st16_closed_AdminVerify() {
        Account a = new Account("ACC-1001", 100, "Closed");

        a.updateStatus("Verify");

        assertEquals("Closed", a.getStatus());
    }

    @Test
    @DisplayName("ST17: Closed + AdminReject -> illegal, stays Closed")
    void st17_closed_AdminReject() {
        Account a = new Account("ACC-1001", 100, "Closed");

        a.updateStatus("AdminAction");

        assertEquals("Closed", a.getStatus());
    }

    @Test
    @DisplayName("ST18: Closed + Violation -> illegal, stays Closed")
    void st18_closed_Violation() {
        Account a = new Account("ACC-1001", 100, "Closed");

        a.updateStatus("Violation");

        assertEquals("Closed", a.getStatus());
    }

    @Test
    @DisplayName("ST19: Closed + AdminClose -> illegal, stays Closed")
    void st19_closed_AdminClose() {
        Account a = new Account("ACC-1001", 100, "Closed");

        a.updateStatus("AdminAction");

        assertEquals("Closed", a.getStatus());
    }

    @Test
    @DisplayName("ST20: Closed + Appeal -> illegal, stays Closed")
    void st20_closed_Appeal() {
        Account a = new Account("ACC-1001", 100, "Closed");

        a.updateStatus("Appeal");

        assertEquals("Closed", a.getStatus());
    }

    @Test
    @DisplayName("ST21: full path Unverified -> Verified -> Suspended -> Verified -> Closed")
    void st21_fullPath() {
        Account a = new Account("ACC-1001", 100, "Unverified");

        a.updateStatus("Verify");
        assertEquals("Verified", a.getStatus());

        a.updateStatus("Violation");
        assertEquals("Suspended", a.getStatus());

        a.updateStatus("Appeal");
        assertEquals("Verified", a.getStatus());

        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }

    @Test
    @DisplayName("ST22: unknown trigger -> status does not change")
    void st22_unknownTrigger() {
        Account a = new Account("ACC-1001", 100, "Verified");

        a.updateStatus("banana");

        assertEquals("Verified", a.getStatus());
    }
}
