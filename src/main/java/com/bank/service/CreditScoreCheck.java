package com.bank.service;

// Client Credit Score Check for high-value withdrawals, transfers and loans
public class CreditScoreCheck {

    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 850;
    private static final int HIGH_VALUE_MIN_SCORE = 600;
    private static final double HIGH_VALUE_LIMIT = 500;

    private String message = "";

    public boolean isApproved(int creditScore, double amount, String accountStatus) {
        message = "";

        // status first: a closed or suspended account is rejected whatever the score is
        if (!"Verified".equals(accountStatus)) {
            return false;
        }
        validateScore(creditScore);

        if (amount > HIGH_VALUE_LIMIT && creditScore < HIGH_VALUE_MIN_SCORE) {
            message = "Transaction denied: Credit score below 600 threshold for high-value requests.";
            return false;
        }
        return true;
    }

    // reason of the last denial, empty if there is none
    public String getMessage() {
        return message;
    }

    private void validateScore(int creditScore) {
        if (creditScore < MIN_SCORE || creditScore > MAX_SCORE) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }
    }
}
