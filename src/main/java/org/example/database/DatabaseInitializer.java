package org.example.database;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseInitializer {

    public static void initialize() {
        try {
            System.out.println("WORKING DIR = " + System.getProperty("user.dir"));
            Connection con = DBConnection.connect();

            if (con == null) {
                System.out.println("Database connection failed!");
                return;
            }

            Statement stmt = con.createStatement();

            // إضافة spentAmount لجدول BudgetCycle
            String cycleTable = """
                CREATE TABLE IF NOT EXISTS BudgetCycle (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    totalAllowance REAL NOT NULL,
                    spentAmount REAL DEFAULT 0, 
                    safeDailyLimit REAL,
                    remainingBalance REAL NOT NULL,
                    startDate TEXT NOT NULL,
                    endDate TEXT NOT NULL,
                    lastOpenedDate TEXT,
                    status TEXT DEFAULT 'ACTIVE'
                );
            """;

            String categoryTable = """
                CREATE TABLE IF NOT EXISTS Categories (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE
                );
            """;

            String expenseTable = """
                CREATE TABLE IF NOT EXISTS Expenses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    amount REAL NOT NULL,
                    timestamp TEXT NOT NULL,
                    cycleId INTEGER NOT NULL,
                    categoryId INTEGER NOT NULL,
                    FOREIGN KEY (cycleId) REFERENCES BudgetCycle(id),
                    FOREIGN KEY (categoryId) REFERENCES Categories(id)
                );
            """;

            stmt.execute(cycleTable);
            stmt.execute(categoryTable);
            stmt.execute(expenseTable);

            // Categories Seeding

            stmt.close();
            con.close();
            System.out.println("Database Initialized Successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}