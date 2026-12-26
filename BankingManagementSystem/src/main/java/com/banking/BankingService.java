package com.banking;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;

public class BankingService {
    public void deposit(long accountNumber, BigDecimal amount) throws SQLException {
        long cents = toCents(amount);
        String update = "UPDATE accounts SET balance_cents = balance_cents + ? WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(update)) {
                ps.setLong(1, cents);
                ps.setLong(2, accountNumber);
                if (ps.executeUpdate() == 0) throw new SQLException("Account not found.");
                recordTransaction(con, accountNumber, "DEPOSIT", cents, "Cash deposit");
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
        System.out.println("Deposit successful.");
    }

    public void withdraw(long accountNumber, BigDecimal amount) throws SQLException {
        long cents = toCents(amount);
        String update = "UPDATE accounts SET balance_cents = balance_cents - ? WHERE account_number = ? AND balance_cents >= ?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(update)) {
                ps.setLong(1, cents);
                ps.setLong(2, accountNumber);
                ps.setLong(3, cents);
                if (ps.executeUpdate() == 0) throw new SQLException("Account not found or insufficient balance.");
                recordTransaction(con, accountNumber, "WITHDRAWAL", cents, "Cash withdrawal");
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
        System.out.println("Withdrawal successful.");
    }

    public void transfer(long fromAccount, long toAccount, BigDecimal amount) throws SQLException {
        long cents = toCents(amount);
        if (fromAccount == toAccount) throw new IllegalArgumentException("Choose two different accounts.");
        String debit = "UPDATE accounts SET balance_cents = balance_cents - ? WHERE account_number = ? AND balance_cents >= ?";
        String credit = "UPDATE accounts SET balance_cents = balance_cents + ? WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(debit)) {
                    ps.setLong(1, cents); ps.setLong(2, fromAccount); ps.setLong(3, cents);
                    if (ps.executeUpdate() == 0) throw new SQLException("Sender account not found or insufficient balance.");
                }
                try (PreparedStatement ps = con.prepareStatement(credit)) {
                    ps.setLong(1, cents); ps.setLong(2, toAccount);
                    if (ps.executeUpdate() == 0) throw new SQLException("Receiver account not found.");
                }
                recordTransaction(con, fromAccount, "TRANSFER_OUT", cents, "Transfer to account " + toAccount);
                recordTransaction(con, toAccount, "TRANSFER_IN", cents, "Transfer from account " + fromAccount);
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
        System.out.println("Transfer successful.");
    }

    public void showBalance(long accountNumber) throws SQLException {
        String sql = "SELECT balance_cents FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) System.out.println("Available balance: ₹" + AccountDAO.money(rs.getLong("balance_cents")));
                else System.out.println("Account not found.");
            }
        }
    }

    public void showTransactions(long accountNumber) throws SQLException {
        String sql = "SELECT transaction_id, transaction_type, amount_cents, description, transaction_date " +
                     "FROM transactions WHERE account_number = ? ORDER BY transaction_id DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                System.out.println("\n--- TRANSACTION HISTORY ---");
                while (rs.next()) {
                    found = true;
                    System.out.printf("#%d | %s | ₹%s | %s | %s%n", rs.getLong("transaction_id"),
                            rs.getString("transaction_type"), AccountDAO.money(rs.getLong("amount_cents")),
                            rs.getString("description"), rs.getString("transaction_date"));
                }
                if (!found) System.out.println("No transactions found.");
            }
        }
    }

    private void recordTransaction(Connection con, long accountNumber, String type,
                                   long cents, String description) throws SQLException {
        String sql = "INSERT INTO transactions(account_number, transaction_type, amount_cents, description) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber); ps.setString(2, type); ps.setLong(3, cents); ps.setString(4, description);
            ps.executeUpdate();
        }
    }

    private long toCents(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");
        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY).movePointRight(2).longValueExact();
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Amount must have at most two decimal places and be within the supported range.");
        }
    }
}
