package com.wallet.core;

public class PayTM extends Wallet {

    public PayTM(int walletId, int userId, double balance) {
        super(walletId, userId, balance);
        this.walletType = "PayTM";
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {        // no fee
            balance -= amount;          // subtract exactly the amount
            updateBalanceInDB();
            System.out.println("PayTM: Payment of ₹" + amount + " done successfully!");
            addTransaction("Payment", amount, 0); // fee = 0
            return true;
        } else {
            System.out.println("PayTM: Insufficient balance!");
            return false;
        }
    }
}
