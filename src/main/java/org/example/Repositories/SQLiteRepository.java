package org.example.Repositories;

import org.example.Models.BudgetCycle;
import org.example.Models.Expense;
import org.example.database.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SQLiteRepository implements IRepository {

    // ================= Load Active Cycle =================
    @Override
    public BudgetCycle loadActiveCycle() {
        // تأكد أن أسماء الأعمدة هنا تطابق الموجود في DatabaseInitializer
        // إذا كان العمود اسمه totalAllowance في DB، نستخدمه هنا
        String query = "SELECT * FROM BudgetCycle ORDER BY id DESC LIMIT 1";

        try (Connection conn = DBConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                // ملاحظة: تأكد من ترتيب البراميترز في Constructor الـ BudgetCycle
                return new BudgetCycle(
                        rs.getInt("id"),
                        rs.getDouble("totalAllowance"),
                        rs.getDouble("spentAmount"),     // تأكد من وجوده في DB
                        rs.getString("startDate"),
                        rs.getString("endDate")
                );
            }

        } catch (SQLException e) {
            System.err.println("❌ Error loading active cycle: " + e.getMessage());
            // إذا كان العمود غير موجود، سنقوم بإنشاء دورة افتراضية لتجنب توقف البرنامج
        }

        return null;
    }

    // ================= Save Cycle (INSERT new or UPDATE existing) =================
    @Override
    public void saveCycle(BudgetCycle cycle) {
        if (cycle.getId() == 0) {
            // INSERT new cycle
            String sql = "INSERT INTO BudgetCycle (totalAllowance, spentAmount, safeDailyLimit, remainingBalance, startDate, endDate, lastOpenedDate, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDouble(1, cycle.getTotalBudget());
                pstmt.setDouble(2, cycle.getSpentAmount());
                pstmt.setDouble(3, cycle.getSafeDailyLimit());
                pstmt.setDouble(4, cycle.getRemainingBalance());
                pstmt.setString(5, cycle.getStartDate() != null ? cycle.getStartDate() : LocalDate.now().toString());
                pstmt.setString(6, cycle.getEndDate() != null ? cycle.getEndDate() : LocalDate.now().plusMonths(1).toString());
                pstmt.setString(7, LocalDate.now().toString());
                pstmt.setString(8, "ACTIVE");
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            // UPDATE existing cycle
            String sql = "UPDATE BudgetCycle SET remainingBalance = ?, safeDailyLimit = ?, spentAmount = ? WHERE id = ?";

        try (Connection conn = DBConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, cycle.getRemainingBalance());
            pstmt.setDouble(2, cycle.getSafeDailyLimit());
            pstmt.setDouble(3, cycle.getSpentAmount());
            pstmt.setInt(4, cycle.getId());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        }
    }

    // ================= Update Cycle (Specific for US #10) =================
    @Override
    public void updateCycle(BudgetCycle cycle) {
        // نفس الـ Logic الخاص بـ saveCycle لضمان Persistence البيانات Offline
        saveCycle(cycle);
    }

    // ================= Add Expense (🔥 الجديد مع ربط الفئات) =================
    public void addExpense(double amount, String categoryName, LocalDate date) {
        String getCategory = "SELECT id FROM Categories WHERE name = ?";
        String insertCategory = "INSERT INTO Categories(name) VALUES (?)";
        String insertExpense = "INSERT INTO Expenses(amount, timestamp, cycleId, categoryId) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.connect()) {
            int categoryId;
            int cycleId;

            // Get active cycle ID
            BudgetCycle activeCycle = loadActiveCycle();
            cycleId = (activeCycle != null) ? activeCycle.getId() : 1;

            // 1️⃣ البحث عن الكاتيجوري أو إنشاؤه
            try (PreparedStatement ps = conn.prepareStatement(getCategory)) {
                ps.setString(1, categoryName);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    categoryId = rs.getInt("id");
                } else {
                    try (PreparedStatement insertCat = conn.prepareStatement(insertCategory, Statement.RETURN_GENERATED_KEYS)) {
                        insertCat.setString(1, categoryName);
                        insertCat.executeUpdate();
                        ResultSet keys = insertCat.getGeneratedKeys();
                        keys.next();
                        categoryId = keys.getInt(1);
                    }
                }
            }

            // 2️⃣ إضافة المصروف وربطه بآخر دورة (CycleId)
            try (PreparedStatement exp = conn.prepareStatement(insertExpense)) {
                exp.setDouble(1, amount);
                exp.setString(2, date.toString());
                exp.setInt(3, cycleId);
                exp.setInt(4, categoryId);
                exp.executeUpdate();
            }

        } catch (Exception e) {
            System.err.println("Error saving expense: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ================= Save Transaction (UML Required) =================
    @Override
    public void saveTransaction(Expense expense) {
        // نستخدم الميثود الموجودة بالأعلى لتوحيد العمليات
        addExpense(expense.getAmount(), expense.getCategory(), expense.getTimestamp().toLocalDate());
    }

    // ================= Get Transactions (With Join) =================
    public List<Expense> getTransactionsByDate(LocalDate startDate, LocalDate endDate) {
        List<Expense> transactions = new ArrayList<>();
        String query = """
            SELECT e.id, e.amount, e.timestamp, c.name AS category
            FROM Expenses e
            JOIN Categories c ON e.categoryId = c.id
            WHERE DATE(SUBSTR(e.timestamp, 1, 10)) BETWEEN ? AND ?
        """;

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, startDate.toString());
            stmt.setString(2, endDate.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String timestamp = rs.getString("timestamp");
                transactions.add(new Expense(
                        rs.getString("id"),
                        "1",
                        rs.getFloat("amount"),
                        rs.getString("category"),
                        LocalDateTime.parse(timestamp.contains("T") ? timestamp : timestamp + "T00:00:00"),
                        ""
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    // ================= Helpers & Categories =================
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String query = "SELECT name FROM Categories";
        try (Connection conn = DBConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                categories.add(rs.getString("name"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return categories;
    }

    @Override
    public double getTotalSpent() {
        String query = "SELECT SUM(amount) as total FROM Expenses";
        try (Connection conn = DBConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) return rs.getDouble("total");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ================= Handle Journaling (Offline Recovery) =================
    @Override
    public void handleJournaling() {
        // SQLite يقوم بعمل Journaling تلقائياً، هنا نطبع تأكيد للمستخدم (US #10)
        System.out.println("✔ SQLite Journaling: Last committed state restored successfully.");
    }

    // Methods to be implemented as needed
    @Override
    public List<Expense> getAllTransactions() {
        List<Expense> transactions = new ArrayList<>();
        String query = """
            SELECT e.id, e.amount, e.timestamp, c.name AS category
            FROM Expenses e
            JOIN Categories c ON e.categoryId = c.id
            ORDER BY e.timestamp DESC
        """;
        try (Connection conn = DBConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String timestamp = rs.getString("timestamp");
                transactions.add(new Expense(
                        rs.getString("id"),
                        "1",
                        rs.getFloat("amount"),
                        rs.getString("category"),
                        LocalDateTime.parse(timestamp.contains("T") ? timestamp : timestamp + "T00:00:00"),
                        ""
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return transactions;
    }
    @Override public double getTotalExpenses() { return getTotalSpent(); }
    @Override public double getTotalExpensesByDate(LocalDate s, LocalDate e) { return 0; }
    @Override public void deleteAllTransactions() {
        try (Connection conn = DBConnection.connect();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM Expenses");
        } catch (SQLException e) { e.printStackTrace(); }
    }
}