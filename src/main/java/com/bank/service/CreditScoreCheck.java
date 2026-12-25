package com.bank.service;

public class CreditScoreCheck {

    public boolean isApproved(int creditScore, double amount, String accountStatus) {
        if (!"Verified".equals(accountStatus)) {
            return false;
        }
        if (creditScore < 300 || creditScore > 850) {
            throw new IllegalArgumentException(
                    "Invalid credit score. Score must be between 300 and 850.");
        }
        if (amount > 500 && creditScore < 600) {
            return false;
        }
        return true;
    }

    public String getMessage() {
        return "";
    }
}
