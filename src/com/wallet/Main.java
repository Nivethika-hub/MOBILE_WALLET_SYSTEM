package com.wallet;

import java.sql.*;
import java.util.Scanner;
import com.wallet.core.*;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== MOBILE WALLET SYSTEM ===");
            System.out.println("1. Create User");
            System.out.println("2. Create Wallet");
            System.out.println("3. Add Money");
            System.out.println("4. Make Payment");
            System.out.println("5. Show Balance");
            System.out.println("6. Exit");
            System.out.print("Choose option: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1 -> createUser();
                case 2 -> createWallet();
                case 3 -> addMoney();
                case 4 -> makePayment();
                case 5 -> showBalance();
                case 6 -> {
                    System.out.println("Exiting...");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // ---------------- Create User ----------------
    private static void createUser() {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter phone: ");
        String phone = sc.nextLine();

        try (Connection con = DBConnector.getConnection()) {
            String sql = "INSERT INTO users (name, phone) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);
                System.out.println("User created successfully! Your User ID is: " + userId);
            }

        } catch (Exception e) {
            System.out.println("Error creating user: " + e.getMessage());
        }
    }

    // ---------------- Create Wallet (balance starts at 0) ----------------
    private static void createWallet() {
        System.out.print("Enter your User ID: ");
        int userId = sc.nextInt();

        listWallets(userId);

        System.out.println("Choose wallet type: 1.PayTM 2.GooglePay 3.PhonePe");
        int typeChoice = sc.nextInt();

        Wallet wallet = null;
        double initialBalance = 0; // balance always starts at 0

        switch (typeChoice) {
            case 1 -> wallet = new PayTM(0, userId, initialBalance);
            case 2 -> wallet = new GooglePay(0, userId, initialBalance);
            case 3 -> wallet = new PhonePe(0, userId, initialBalance);
            default -> {
                System.out.println("Invalid wallet type!");
                return;
            }
        }

        // Insert wallet into DB and get wallet_id
        try (Connection con = DBConnector.getConnection()) {
            String sql = "INSERT INTO wallet (user_id, wallet_type, balance) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userId);
            ps.setString(2, wallet.getWalletType());
            ps.setDouble(3, initialBalance);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int walletId = rs.getInt(1);
                System.out.println(wallet.getWalletType() + " wallet created! Your Wallet ID is: " + walletId);
            }

        } catch (Exception e) {
            System.out.println("Error creating wallet: " + e.getMessage());
        }
    }

    // ---------------- List Wallets for a User ----------------
    private static void listWallets(int userId) {
        try (Connection con = DBConnector.getConnection()) {
            String sql = "SELECT wallet_id, wallet_type, balance FROM wallet WHERE user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            System.out.println("Your wallets:");
            boolean hasWallets = false;
            while (rs.next()) {
                hasWallets = true;
                System.out.println("Wallet ID: " + rs.getInt("wallet_id")
                        + ", Type: " + rs.getString("wallet_type")
                        + ", Balance: ₹" + rs.getDouble("balance"));
            }
            if (!hasWallets) System.out.println("No wallets found for this user.");
        } catch (Exception e) {
            System.out.println("Error fetching wallets: " + e.getMessage());
        }
    }

    // ---------------- Add Money ----------------
    private static void addMoney() {
        System.out.print("Enter Wallet ID: ");
        int walletId = sc.nextInt();

        Wallet wallet = getWalletById(walletId);
        if (wallet == null) {
            System.out.println("Wallet not found!");
            return;
        }

        System.out.print("Enter amount to add: ");
        double amount = sc.nextDouble();
        wallet.addMoney(amount);
    }

    // ---------------- Make Payment ----------------
    private static void makePayment() {
        System.out.print("Enter Wallet ID: ");
        int walletId = sc.nextInt();

        Wallet wallet = getWalletById(walletId);
        if (wallet == null) {
            System.out.println("Wallet not found!");
            return;
        }

        System.out.print("Enter amount to pay: ");
        double amount = sc.nextDouble();
        wallet.pay(amount);
    }

    // ---------------- Show Balance ----------------
    private static void showBalance() {
        System.out.print("Enter Wallet ID: ");
        int walletId = sc.nextInt();

        Wallet wallet = getWalletById(walletId);
        if (wallet == null) {
            System.out.println("Wallet not found!");
            return;
        }
        wallet.showBalance();
    }

    // ---------------- Get Wallet from DB ----------------
    private static Wallet getWalletById(int walletId) {
        try (Connection con = DBConnector.getConnection()) {
            String sql = "SELECT wallet_id, user_id, wallet_type, balance FROM wallet WHERE wallet_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, walletId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("user_id");
                String type = rs.getString("wallet_type");
                double balance = rs.getDouble("balance");

                return switch (type) {
                    case "PayTM" -> new PayTM(walletId, userId, balance);
                    case "GooglePay" -> new GooglePay(walletId, userId, balance);
                    case "PhonePe" -> new PhonePe(walletId, userId, balance);
                    default -> null;
                };
            }
        } catch (Exception e) {
            System.out.println("Error fetching wallet: " + e.getMessage());
        }
        return null;
    }
}
