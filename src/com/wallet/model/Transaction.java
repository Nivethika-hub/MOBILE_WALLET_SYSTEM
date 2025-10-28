package com.wallet.model;

import java.time.LocalDateTime;

public class Transaction {
    private String type;
    private double amount;
    private double fee;
    private double balanceAfter;
    private LocalDateTime time;

    public Transaction(String type, double amount, double fee, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.fee = fee;
        this.balanceAfter = balanceAfter;
        this.time = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "[" + time + "] " + type + " ₹" + amount + " | Fee: ₹" + fee + " | Balance After: ₹" + balanceAfter;
    }
}
