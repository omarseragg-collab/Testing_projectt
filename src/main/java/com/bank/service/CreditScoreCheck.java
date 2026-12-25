package com.bank.service;

public class CreditScoreCheck {

    private String message = "";

    public boolean isApproved(int creditScore, double amount, String accountStatus) {
        message = "";
        if (!"Verified".equals(accountStatus)) {
            return false;
        }
        if (creditScore < 300 || creditScore > 850) {
            throw new IllegalArgumentException(
                    "Invalid credit score. Score must be between 300 and 850.");
        }
        if (amount > 500 && creditScore < 600) {
            message = "Transaction denied: Credit score below 600 threshold for high-value requests.";
            return false;
        }
        return true;
    }

    public String getMessage() {
        return message;
    }
}
