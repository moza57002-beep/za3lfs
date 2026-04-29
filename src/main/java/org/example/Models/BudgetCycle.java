package org.example.Models;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BudgetCycle {
    private int id;
    private double totalBudget;
    private double spentAmount;
    private double remainingBalance;
    private double safeDailyLimit;
    private String startDate;
    private String endDate;

    public BudgetCycle(int id, double totalBudget, double spentAmount, String startDate, String endDate) {
        this.id = id;
        this.totalBudget = totalBudget;
        this.spentAmount = spentAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        recalculate();
    }

    public void recalculate() {
        this.remainingBalance = this.totalBudget - this.spentAmount;
        updateSafeDailyLimit();
    }

    public void updateSafeDailyLimit() {
        long days = getDaysRemaining();
        this.safeDailyLimit = this.remainingBalance / days;
    }

    public long getDaysRemaining() {
        LocalDate end = LocalDate.parse(this.endDate);
        LocalDate today = LocalDate.now();
        long days = ChronoUnit.DAYS.between(today, end);
        return Math.max(days, 1);
    }

    public void addExpense(double amount) {
        this.spentAmount += amount;
        recalculate();
    }

    // Getters
    public int getId() { return id; }
    public double getTotalBudget() { return totalBudget; }
    public double getSpentAmount() { return spentAmount; }
    public double getRemainingBalance() { return remainingBalance; }
    public double getSafeDailyLimit() { return safeDailyLimit; }
    public String getEndDate() { return endDate; }
    public String getStartDate() { return startDate; }
}