package com.bank.model;

/**
 * Corrected Account that follows the TA's final specification (Guidelines, Fall 2026).
 * Used as the "fixed" reference next to the TA's code under test (package banking).
 *
 * Transitions (illegal ones throw IllegalStateException and leave the state unchanged):
 *   verify()          UNVERIFIED -> VERIFIED   (AdminVerify)
 *   reject()          UNVERIFIED -> CLOSED     (AdminReject / timeout)
 *   reportViolation() VERIFIED   -> SUSPENDED  (Violation)
 *   adminClose()      VERIFIED   -> CLOSED, SUSPENDED -> CLOSED (AdminClose)
 *   appeal()          SUSPENDED  -> VERIFIED   (Appeal)
 *   CLOSED is terminal: every transition out of it is illegal.
 *
 * Operations (return false and change nothing when rejected):
 *   UNVERIFIED: nothing allowed
 *   VERIFIED:   deposit, withdraw, transfer
 *   SUSPENDED:  deposit only (dashboard spec disables only Withdraw and Transfer)
 *   CLOSED:     nothing allowed
 *   Transfers: amount > 0, <= balance, <= $1,000 per transaction and <= $1,000 per day in total.
 */
public class Account {

    /** Max transfer per transaction and per day (TA spec). */
    public static final double TRANSFER_LIMIT = 1_000;

    private double balance;
    private AccountState state;
    private double transferredToday;

    public Account(double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.balance = initialBalance;
        this.state = AccountState.UNVERIFIED;
    }

    // ---------- Operations ----------

    public boolean deposit(double amount) {
        if (!canReceive() || amount <= 0) return false;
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
        if (state != AccountState.VERIFIED || !target.canReceive()) return false;
        if (amount <= 0 || amount > balance) return false;
        if (amount > TRANSFER_LIMIT || transferredToday + amount > TRANSFER_LIMIT) return false;
        balance -= amount;
        target.balance += amount;
        transferredToday += amount;
        return true;
    }

    /** Resets the daily transfer total (called once per day). */
    public void startNewDay() {
        transferredToday = 0;
    }

    private boolean canReceive() {
        return state == AccountState.VERIFIED || state == AccountState.SUSPENDED;
    }

    // ---------- State transitions (events) ----------

    public void verify() {
        requireState("verify", AccountState.UNVERIFIED);
        state = AccountState.VERIFIED;
    }

    public void reject() {
        requireState("reject", AccountState.UNVERIFIED);
        state = AccountState.CLOSED;
    }

    public void reportViolation() {
        requireState("reportViolation", AccountState.VERIFIED);
        state = AccountState.SUSPENDED;
    }

    public void adminClose() {
        requireState("adminClose", AccountState.VERIFIED, AccountState.SUSPENDED);
        state = AccountState.CLOSED;
    }

    public void appeal() {
        requireState("appeal", AccountState.SUSPENDED);
        state = AccountState.VERIFIED;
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

    public double getTransferredToday() {
        return transferredToday;
    }
}
