package com.wallet.core;

public class PhonePe extends Wallet {

    public PhonePe(int walletId, int userId, double balance) {
        super(walletId, userId, balance);
        this.walletType = "PhonePe";
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            updateBalanceInDB();
            System.out.println("PhonePe: Payment of ₹" + amount + " done successfully!");
            addTransaction("Payment", amount, 0); // fee = 0
            return true;
        } else {
            System.out.println("PhonePe: Insufficient balance!");
            return false;
        }
    }
}
