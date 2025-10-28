package com.wallet.core;

import java.sql.Connection;
import java.sql.PreparedStatement;

import com.wallet.DBConnector;

public abstract class Wallet {
    protected int walletId;
    protected int userId;
    protected String walletType;
    protected double balance;

    public Wallet(int walletId, int userId, double balance) {
        this.walletId = walletId;
        this.userId = userId;
        this.balance = balance;
    }

    // Abstract method for payments
    public abstract boolean pay(double amount);

    // Add money method
    public void addMoney(double amount) {
        balance += amount;
        updateBalanceInDB();
        System.out.println("₹" + amount + " added successfully!"); // ✅ no current balance

        // Record transaction
        addTransaction("Add Money", amount, 0);
    }

    // Update balance in wallets table
    protected void updateBalanceInDB() {
        try (Connection con = DBConnector.getConnection()) {
            String sql = "UPDATE wallet SET balance=? WHERE wallet_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDouble(1, balance);
            ps.setInt(2, walletId);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error updating balance: " + e.getMessage());
        }
    }

    // Record transaction in transactions table
    protected void addTransaction(String type, double amount, double fee) {
        try (Connection con = DBConnector.getConnection()) {
            String sql = "INSERT INTO transactions (wallet_id, txn_type, amount, fee, balance_after) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, walletId);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setDouble(4, fee);
            ps.setDouble(5, balance);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error inserting transaction: " + e.getMessage());
        }
    }

    // Show balance
    public void showBalance() {
        System.out.println(walletType + " balance: ₹" + balance);
    }

    // Getters
    public int getWalletId() { return walletId; }
    public double getBalance() { return balance; }
    public String getWalletType() { return walletType; }
}
