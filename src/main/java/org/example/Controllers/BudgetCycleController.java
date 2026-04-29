package org.example.Controllers;

import org.example.Models.BudgetCycle;
import org.example.Repositories.IRepository;
import org.example.Repositories.SQLiteRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BudgetCycleController {
    private IRepository repository = new SQLiteRepository();

    public void triggerDailyRollover() {
        BudgetCycle activeCycle = repository.loadActiveCycle();
        if (activeCycle != null) {
            activeCycle.updateSafeDailyLimit();
            repository.updateCycle(activeCycle);
        }
    }

    public double calculateSafeDailyLimit() {
        BudgetCycle cycle = repository.loadActiveCycle();
        if (cycle != null) {
            cycle.updateSafeDailyLimit();
            repository.updateCycle(cycle);
            return cycle.getSafeDailyLimit();
        }
        return 0;
    }

    public double getRemainingBalance() {
        BudgetCycle cycle = repository.loadActiveCycle();
        return (cycle != null) ? cycle.getRemainingBalance() : 0;
    }

    public void updateAfterExpense(double expenseAmount) {
        BudgetCycle cycle = repository.loadActiveCycle();
        if (cycle != null) {
            cycle.addExpense(expenseAmount);
            repository.updateCycle(cycle);
        }
    }

    public void handleOfflineRecovery() {
        repository.handleJournaling();
    }

    public BudgetCycle loadActiveCycle() {
        return repository.loadActiveCycle();
    }

    public void initializeCycle(double totalAllowance, LocalDate startDate, LocalDate endDate) {
        if (endDate == null || startDate == null) {
            throw new IllegalArgumentException("Please select both start and end dates.");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date.");
        }
        if (totalAllowance <= 0) {
            throw new IllegalArgumentException("Allowance must be greater than zero.");
        }
        BudgetCycle cycle = new BudgetCycle(0, totalAllowance, 0, startDate.toString(), endDate.toString());
        cycle.updateSafeDailyLimit();
        repository.saveCycle(cycle);
    }

    public double getTotalAllowance() {
        BudgetCycle cycle = repository.loadActiveCycle();
        return (cycle != null) ? cycle.getTotalBudget() : 0;
    }

    public Map<String, Double> getCategoryBreakdown() {
        Map<String, Double> breakdown = new HashMap<>();
        List<org.example.Models.Expense> expenses = repository.getAllTransactions();
        for (org.example.Models.Expense exp : expenses) {
            String cat = exp.getCategory();
            breakdown.merge(cat, (double) exp.getAmount(), Double::sum);
        }
        return breakdown;
    }

    public String checkThresholdAlert(double totalSpent) {
        BudgetCycle cycle = repository.loadActiveCycle();
        if (cycle == null) return null;
        double totalAllowance = cycle.getTotalBudget();
        double ratio = totalAllowance > 0 ? totalSpent / totalAllowance : 0;
        if (ratio >= 1.0) return "Budget exhausted! No more spending.";
        if (ratio >= 0.8) return "Warning: 80% of budget spent!";
        if (ratio >= 0.5) return "Caution: 50% of budget spent.";
        return null;
    }

    public int getRemainingDays() {
        BudgetCycle cycle = repository.loadActiveCycle();
        if (cycle == null) return 0;
        LocalDate end = LocalDate.parse(cycle.getEndDate());
        long days = ChronoUnit.DAYS.between(LocalDate.now(), end);
        return days >= 0 ? (int) days + 1 : 0;
    }

    // US#11: Cycle Reset and Data Clearance
    public void resetCurrentCycle() {
        repository.deleteAllTransactions();
        try (java.sql.Connection conn = org.example.database.DBConnection.connect();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM BudgetCycle");
        } catch (java.sql.SQLException e) { e.printStackTrace(); }
    }
}