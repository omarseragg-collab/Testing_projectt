package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Integration testing: GUI -> ClientController -> AccountService -> Account
// The GUI (dashboard.html) shows exactly the String the controller returns, so the
// controller's messages are what the user sees in the notification box.
//
// Part 1 (IT01-IT08): ClientController with a MOCKED AccountService / Account (Mockito).
//                     Tests the controller alone: does it call the right service method
//                     with the right arguments, and map true/false to the right message?
// Part 2 (IT09-IT17): Real objects, no mocks. Tests the whole chain working together.
//
// IT07 is EXPECTED TO FAIL: the TA's controller prints "($1000.0)" instead of "($1,000.00)" (DEF-05).
class IntegrationTest {

    // Lets Mockito's Byte Buddy run on very new JDKs (e.g. JDK 27) that it does not officially know yet.
    // Must run before the first mock is created.
    static {
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    private static final double DELTA = 0.001;

    // ========== Part 1: controller with mocks ==========
    @Nested
    @DisplayName("Part 1: ClientController with mocked AccountService")
    class WithMocks {

        private AccountService service;      // mock
        private ClientController controller; // real object under test

        @BeforeEach
        void setUp() {
            service = mock(AccountService.class);
            controller = new ClientController(service);
        }

        @Test
        @DisplayName("IT01: deposit accepted by service -> 'Deposit successful'")
        void it01_depositSuccessMessage() {
            when(service.processDeposit("ACC-1001", 100.0)).thenReturn(true);

            String msg = controller.handleDeposit("ACC-1001", 100.0);

            assertEquals("Deposit successful", msg);
            verify(service, times(1)).processDeposit("ACC-1001", 100.0);
            verifyNoMoreInteractions(service);
        }

        @Test
        @DisplayName("IT02: deposit rejected by service -> failure message")
        void it02_depositFailureMessage() {
            when(service.processDeposit("ACC-1001", -50.0)).thenReturn(false);

            String msg = controller.handleDeposit("ACC-1001", -50.0);

            assertEquals("Deposit failed: Invalid amount or account closed", msg);
            verify(service).processDeposit("ACC-1001", -50.0);
        }

        @Test
        @DisplayName("IT03: withdrawal accepted by service -> 'Withdrawal successful'")
        void it03_withdrawSuccessMessage() {
            when(service.processWithdrawal("ACC-1001", 40.0)).thenReturn(true);

            String msg = controller.handleWithdrawal("ACC-1001", 40.0);

            assertEquals("Withdrawal successful", msg);
            verify(service).processWithdrawal("ACC-1001", 40.0);
            verify(service, never()).processDeposit(anyString(), anyDouble());
        }

        @Test
        @DisplayName("IT04: withdrawal rejected by service -> failure message")
        void it04_withdrawFailureMessage() {
            when(service.processWithdrawal("ACC-1001", 999.0)).thenReturn(false);

            String msg = controller.handleWithdrawal("ACC-1001", 999.0);

            assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount", msg);
        }

        @Test
        @DisplayName("IT05: transfer, source account not found -> 'Transfer failed: Account not found'")
        void it05_transferSourceNotFound() {
            Account target = mock(Account.class);
            when(service.findAccount("ACC-0000")).thenReturn(null);
            when(service.findAccount("ACC-2002")).thenReturn(target);

            String msg = controller.handleTransfer("ACC-0000", "ACC-2002", 100.0);

            assertEquals("Transfer failed: Account not found", msg);
            verifyNoInteractions(target); // no money moved
        }

        @Test
        @DisplayName("IT06: transfer success -> controller passes the $1,000 limit to Account.transfer")
        void it06_transferSuccessPassesLimit() {
            Account source = mock(Account.class);
            Account target = mock(Account.class);
            when(service.findAccount("ACC-1001")).thenReturn(source);
            when(service.findAccount("ACC-2002")).thenReturn(target);
            when(source.transfer(target, 500.0, 1000.0)).thenReturn(true);

            String msg = controller.handleTransfer("ACC-1001", "ACC-2002", 500.0);

            assertEquals("Transfer successful", msg);
            verify(source).transfer(target, 500.0, 1000.0); // limit = 1000.0
        }

        @Test
        @DisplayName("IT07: transfer rejected -> message must show the limit as ($1,000.00)")
        // Expected to FAIL: actual message ends with ($1000.0) (DEF-05)
        void it07_transferFailureMessageFormat() {
            Account source = mock(Account.class);
            Account target = mock(Account.class);
            when(service.findAccount("ACC-1001")).thenReturn(source);
            when(service.findAccount("ACC-2002")).thenReturn(target);
            when(source.transfer(any(), anyDouble(), anyDouble())).thenReturn(false);

            String msg = controller.handleTransfer("ACC-1001", "ACC-2002", 1500.0);

            assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)", msg);
        }

        @Test
        @DisplayName("IT08: deposit goes through the service only, never findAccount/withdraw")
        void it08_depositCallsOnlyProcessDeposit() {
            when(service.processDeposit(anyString(), anyDouble())).thenReturn(true);

            controller.handleDeposit("ACC-1001", 10.0);

            verify(service).processDeposit("ACC-1001", 10.0);
            verify(service, never()).processWithdrawal(anyString(), anyDouble());
            verify(service, never()).findAccount(anyString());
        }
    }

    // ========== Part 2: real objects, full chain ==========
    @Nested
    @DisplayName("Part 2: Controller -> Service -> Account with real objects")
    class FullChain {

        private AccountService service;
        private ClientController controller;
        private Account verified;   // ACC-1001, balance 1000
        private Account other;      // ACC-2002, balance 0
        private Account suspended;  // ACC-3003, balance 300
        private Account closed;     // ACC-4004, balance 200

        @BeforeEach
        void setUp() {
            service = new AccountService();
            verified = new Account("ACC-1001", 1000, "Verified");
            other = new Account("ACC-2002", 0, "Verified");
            suspended = new Account("ACC-3003", 300, "Suspended");
            closed = new Account("ACC-4004", 200, "Closed");
            service.addAccount(verified);
            service.addAccount(other);
            service.addAccount(suspended);
            service.addAccount(closed);
            controller = new ClientController(service);
        }

        @Test
        @DisplayName("IT09: deposit 50 on Verified -> success message, balance 1050")
        void it09_depositFlow() {
            assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 50));
            assertEquals(1050, verified.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT10: deposit on Closed -> failure message, balance unchanged")
        void it10_depositClosedFlow() {
            assertEquals("Deposit failed: Invalid amount or account closed", controller.handleDeposit("ACC-4004", 50));
            assertEquals(200, closed.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT11: withdraw from Suspended -> failure message, balance unchanged")
        void it11_withdrawSuspendedFlow() {
            assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                    controller.handleWithdrawal("ACC-3003", 50));
            assertEquals(300, suspended.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT12: deposit to unknown account ACC-9999 -> failure, no account changed")
        // Note: the message says 'Invalid amount or account closed' even though the account does not exist (DEF-09)
        void it12_unknownAccountDeposit() {
            String msg = controller.handleDeposit("ACC-9999", 50);

            assertTrue(msg.startsWith("Deposit failed"));
            assertEquals(1000, verified.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT13: transfer 500 from ACC-1001 to ACC-2002 -> both balances updated")
        void it13_transferFlow() {
            assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-2002", 500));
            assertEquals(500, verified.getBalance(), DELTA);
            assertEquals(500, other.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT14: transfer 1000.01 (over limit) -> failure, balances unchanged")
        void it14_transferOverLimitFlow() {
            String msg = controller.handleTransfer("ACC-1001", "ACC-2002", 1000.01);

            assertTrue(msg.startsWith("Transfer failed"));
            assertEquals(1000, verified.getBalance(), DELTA);
            assertEquals(0, other.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT15: transfer to a Closed account -> failure, balances unchanged")
        void it15_transferToClosedFlow() {
            String msg = controller.handleTransfer("ACC-1001", "ACC-4004", 100);

            assertTrue(msg.startsWith("Transfer failed"));
            assertEquals(1000, verified.getBalance(), DELTA);
            assertEquals(200, closed.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT16: transfer to unknown account -> 'Account not found', balance unchanged")
        void it16_transferUnknownTarget() {
            assertEquals("Transfer failed: Account not found", controller.handleTransfer("ACC-1001", "ACC-9999", 100));
            assertEquals(1000, verified.getBalance(), DELTA);
        }

        @Test
        @DisplayName("IT17: withdraw from unknown account ACC-9999 -> failure, no account changed")
        void it17_unknownAccountWithdraw() {
            String msg = controller.handleWithdrawal("ACC-9999", 50);

            assertTrue(msg.startsWith("Withdrawal failed"));
            assertEquals(1000, verified.getBalance(), DELTA);
        }
    }
}
