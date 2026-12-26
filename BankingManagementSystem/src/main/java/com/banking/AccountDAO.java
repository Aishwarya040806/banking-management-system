package com.banking;

import java.math.BigDecimal;
import java.sql.*;

public class AccountDAO {
    public long createAccount(String name, String email, String phone) throws SQLException {
        String sql = "INSERT INTO accounts(customer_name, email, phone, balance_cents) VALUES (?, ?, ?, 0)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.executeUpdate();
            try (Statement statement = con.createStatement();
                 ResultSet rs = statement.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Account number could not be generated.");
    }

    public void showAccount(long accountNumber) throws SQLException {
        String sql = "SELECT account_number, customer_name, email, phone, balance_cents, created_at FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Account not found.");
                    return;
                }
                System.out.println("\n--- ACCOUNT DETAILS ---");
                System.out.println("Account number : " + rs.getLong("account_number"));
                System.out.println("Customer name : " + rs.getString("customer_name"));
                System.out.println("Email         : " + rs.getString("email"));
                System.out.println("Phone         : " + rs.getString("phone"));
                System.out.println("Balance       : ₹" + money(rs.getLong("balance_cents")));
                System.out.println("Created       : " + rs.getString("created_at"));
            }
        }
    }

    static BigDecimal money(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }
}
