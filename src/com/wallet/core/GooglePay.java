package com.wallet.core;

public class GooglePay extends Wallet {

    public GooglePay(int walletId, int userId, double balance) {
        super(walletId, userId, balance);
        this.walletType = "GooglePay";
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            updateBalanceInDB();
            System.out.println("GooglePay: Payment of ₹" + amount + " done successfully!");
            addTransaction("Payment", amount, 0); // fee = 0
            return true;
        } else {
            System.out.println("GooglePay: Insufficient balance!");
            return false;
        }
    }
}
