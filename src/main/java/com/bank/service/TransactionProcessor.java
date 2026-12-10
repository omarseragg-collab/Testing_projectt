package com.bank.service;

import com.bank.model.Account;

/**
 * Processes a batch of withdrawals on one account (code under test for white-box loop coverage).
 *
 * Rules:
 *  - null account or null batch -> nothing is processed, returns 0
 *  - withdrawals are processed in order
 *  - processing STOPS (break) before the total withdrawn would exceed DAILY_LIMIT
 *  - a withdrawal the account rejects is skipped; processing continues with the next one
 *  - returns how many withdrawals succeeded
 */
public class TransactionProcessor {

    /** Maximum total amount that may be withdrawn in one batch. */
    public static final double DAILY_LIMIT = 5_000;

    public int processWithdrawals(Account account, double[] amounts) {
        if (account == null || amounts == null) return 0;

        int processed = 0;
        double total = 0;

        for (int i = 0; i < amounts.length; i++) {
            if (total + amounts[i] > DAILY_LIMIT) break;

            if (account.withdraw(amounts[i])) {
                total += amounts[i];
                processed++;
            }
        }
        return processed;
    }
}
