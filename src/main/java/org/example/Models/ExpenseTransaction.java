package org.example.Models;

import java.time.LocalDateTime;

public class ExpenseTransaction {
    private double amount;
    private String category;
    private LocalDateTime date;

    public ExpenseTransaction(double amount, String category) {
        this.amount = amount;
        this.category = category;
        this.date = LocalDateTime.now();
    }

    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public LocalDateTime getDate() { return date; }
}