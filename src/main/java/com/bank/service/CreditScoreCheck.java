package com.bank.service;

public class CreditScoreCheck {

    public boolean isApproved(int creditScore, double amount, String accountStatus) {
        return "Verified".equals(accountStatus);
    }
}
