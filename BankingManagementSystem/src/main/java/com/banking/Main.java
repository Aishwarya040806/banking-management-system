package com.banking;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private static final Scanner SC = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            DBConnection.initializeDatabase();
        } catch (SQLException ex) {
            System.out.println("Could not initialize SQLite database: " + ex.getMessage());
            return;
        }

        AccountDAO accountDAO = new AccountDAO();
        BankingService service = new BankingService();

        System.out.println("==================================");
        System.out.println("     BANKING MANAGEMENT SYSTEM");
        System.out.println("==================================");

        while (true) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1 -> createAccount(accountDAO);
                    case 2 -> accountDAO.showAccount(readLong("Enter account number: "));
                    case 3 -> service.deposit(readLong("Enter account number: "), readAmount("Enter deposit amount: "));
                    case 4 -> service.withdraw(readLong("Enter account number: "), readAmount("Enter withdrawal amount: "));
                    case 5 -> service.transfer(readLong("Sender account number: "),
                            readLong("Receiver account number: "), readAmount("Transfer amount: "));
                    case 6 -> service.showBalance(readLong("Enter account number: "));
                    case 7 -> service.showTransactions(readLong("Enter account number: "));
                    case 8 -> {
                        System.out.println("Thank you for using the Banking Management System.");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please select 1 to 8.");
                }
            } catch (SQLException | IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("1. Create account");
        System.out.println("2. View account details");
        System.out.println("3. Deposit money");
        System.out.println("4. Withdraw money");
        System.out.println("5. Transfer money");
        System.out.println("6. Check balance");
        System.out.println("7. View transaction history");
        System.out.println("8. Exit");
    }

    private static void createAccount(AccountDAO dao) throws SQLException {
        System.out.print("Customer name: ");
        String name = SC.nextLine().trim();
        System.out.print("Email: ");
        String email = SC.nextLine().trim();
        System.out.print("Phone: ");
        String phone = SC.nextLine().trim();

        if (name.isBlank() || email.isBlank() || phone.isBlank()) {
            throw new IllegalArgumentException("All fields are required.");
        }
        long accountNumber = dao.createAccount(name, email, phone);
        System.out.println("Account created successfully. Your account number is: " + accountNumber);
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        try { return Integer.parseInt(SC.nextLine().trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Enter a valid whole number."); }
    }

    private static long readLong(String prompt) {
        System.out.print(prompt);
        try { return Long.parseLong(SC.nextLine().trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Enter a valid account number."); }
    }

    private static BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        try { return new BigDecimal(SC.nextLine().trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Enter a valid amount."); }
    }
}
