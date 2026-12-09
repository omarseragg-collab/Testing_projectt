package com.bank.model;

/**
 * Updated Account that follows the TA's state diagram.
 *
 * Transitions (illegal ones throw IllegalStateException and leave the state unchanged):
 *   verify()          UNVERIFIED -> VERIFIED
 *   reportViolation() UNVERIFIED -> SUSPENDED, VERIFIED -> SUSPENDED
 *   adminClose()      SUSPENDED  -> CLOSED,    VERIFIED -> CLOSED (assumption, pending TA confirmation)
 *   appeal()          SUSPENDED  -> VERIFIED,  CLOSED   -> SUSPENDED
 *
 * Operations (return false and change nothing when rejected):
 *   deposit / withdraw / transfer only in VERIFIED, amount must be > 0.
 *   UNVERIFIED, SUSPENDED and CLOSED are view only.
 */
public class Account {

    /** Maximum amount per single transfer. Team assumption: the PDF does not define a value. */
    public static final double TRANSFER_LIMIT = 10_000;

    private double balance;
    private AccountState state;

    public Account(double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.balance = initialBalance;
        this.state = AccountState.UNVERIFIED;
    }

    // ---------- Operations ----------

    public boolean deposit(double amount) {
        if (state != AccountState.VERIFIED || amount <= 0) return false;
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (state != AccountState.VERIFIED || amount <= 0) return false;
        if (amount > balance) return false;
        balance -= amount;
        return true;
    }

    /** Moves money to target. All checks happen before any balance changes. */
    public boolean transfer(Account target, double amount) {
        if (target == null || target == this) return false;
        if (state != AccountState.VERIFIED || target.state != AccountState.VERIFIED) return false;
        if (amount <= 0 || amount > TRANSFER_LIMIT) return false;
        if (amount > balance) return false;
        balance -= amount;
        target.balance += amount;
        return true;
    }

    // ---------- State transitions (events) ----------

    public void verify() {
        requireState("verify", AccountState.UNVERIFIED);
        state = AccountState.VERIFIED;
    }

    public void reportViolation() {
        requireState("reportViolation", AccountState.UNVERIFIED, AccountState.VERIFIED);
        state = AccountState.SUSPENDED;
    }

    public void adminClose() {
        requireState("adminClose", AccountState.SUSPENDED, AccountState.VERIFIED);
        state = AccountState.CLOSED;
    }

    public void appeal() {
        requireState("appeal", AccountState.SUSPENDED, AccountState.CLOSED);
        state = (state == AccountState.SUSPENDED) ? AccountState.VERIFIED : AccountState.SUSPENDED;
    }

    private void requireState(String event, AccountState... allowed) {
        for (AccountState s : allowed) {
            if (state == s) return;
        }
        throw new IllegalStateException("Illegal transition: " + event + " from " + state);
    }

    // ---------- Getters ----------

    public double getBalance() {
        return balance;
    }

    public AccountState getState() {
        return state;
    }
}
