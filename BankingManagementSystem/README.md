# Banking Management System (Java + SQLite)

A beginner-friendly console banking application built with Java 17, JDBC, SQLite, and Maven. It does **not** require MySQL, MySQL Server, or MySQL Workbench.

## Features
- Create a bank account
- View account details
- Deposit money
- Withdraw money (prevents overdrafts)
- Transfer money between accounts
- Check account balance
- View transaction history

## Requirements
- JDK 17 or newer
- Maven 3.8 or newer
- VS Code (recommended) with the Extension Pack for Java
- Internet access the first time Maven downloads the SQLite JDBC dependency

You do not need to install SQLite separately. The SQLite JDBC library is downloaded automatically by Maven, and the database file is created by the application.

## Run in VS Code (Windows)

1. Extract `BankingManagementSystem.zip`.
2. Open VS Code.
3. Select **File → Open Folder** and choose the extracted `BankingManagementSystem` folder (the folder containing `pom.xml`).
4. Open **Terminal → New Terminal**.
5. Check Java and Maven:

   ```powershell
   java -version
   mvn -version
   ```

6. Compile the project:

   ```powershell
   mvn clean compile
   ```

7. Start the application:

   ```powershell
   mvn exec:java -Dexec.mainClass="com.banking.Main"
   ```

The first run downloads the SQLite JDBC dependency. The program automatically creates `banking.db` in the project folder and creates its tables. No database username, password, SQL script execution, or server setup is needed.

## Try the application

1. Choose `1` to create an account. Enter a name, email, and phone number. Keep the generated account number.
2. Choose `3` to deposit money into that account.
3. Choose `6` to check its balance.
4. Choose `4` to withdraw money.
5. Create a second account and choose `5` to transfer money between the two accounts.
6. Choose `7` to view an account's transaction history.
7. Choose `8` to exit.

The `banking.db` file stores your data, so accounts and transactions remain available after you close and reopen the program. Do not delete this file unless you want to reset the local database.

## Project structure

```text
BankingManagementSystem/
├── database/
│   └── banking.sql
├── src/main/java/com/banking/
│   ├── AccountDAO.java
│   ├── BankingService.java
│   ├── DBConnection.java
│   └── Main.java
├── pom.xml
└── README.md
```

## Concepts demonstrated
- Java classes and methods
- JDBC and SQL CRUD operations
- SQLite relational tables and foreign keys
- PreparedStatement to parameterize SQL queries
- BigDecimal for money input and integer cents for precise storage
- Database transactions (commit/rollback) for deposits, withdrawals, and transfers
- Maven dependency management

## Important note
This is an educational console project, not production banking software. It does not implement customer authentication, authorization, encryption of sensitive data, regulatory controls, or production-grade audit/security processes. Test it locally before describing it as a completed resume project.
