package org.example.Models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Expense {

    private String expenseId;
    private float amount;
    private String categoryId;
    private String cycleId;
    private LocalDateTime timestamp;
    private String note;

    private static final double MAX_AMOUNT = 9_999_999_999d;

    public Expense() {
        this.amount = 0f;
    }

    public Expense(String cycleId, float amount, String categoryId) {
        if (amount <= 0 || amount > MAX_AMOUNT) {
            throw new IllegalArgumentException("Please enter a valid number");
        }
        if (categoryId == null || categoryId.trim().isEmpty()) {
            throw new IllegalArgumentException("Category must not be empty");
        }
        this.expenseId = UUID.randomUUID().toString();
        this.cycleId = cycleId;
        this.amount = amount;
        this.categoryId = categoryId;
        this.timestamp = LocalDateTime.now();
        this.note = null;
    }

    // ✅ constructor للـ Repository
    public Expense(String expenseId,
                   String cycleId,
                   float amount,
                   String categoryId,
                   LocalDateTime timestamp,
                   String note) {

        this.expenseId = expenseId;
        this.cycleId = cycleId;
        this.amount = amount;
        this.categoryId = categoryId;
        this.timestamp = timestamp;
        this.note = note;
    }

    public String getExpenseId() { return expenseId; }

    public float getAmount() { return amount; }

    public String getCategoryId() { return categoryId; }

    // ✅ مهم علشان الكود اللي في Controller
    public String getCategory() {
        return categoryId;
    }

    public String getCycleId() { return cycleId; }

    public LocalDateTime getTimestamp() { return timestamp; }

    // ✅ تحويل للتاريخ (matching مع الفلترة)
    public LocalDate getDate() {
        return timestamp.toLocalDate();
    }

    public String getNote() { return note; }

    public void setAmount(float amount) {
        if (amount <= 0 || amount > MAX_AMOUNT) {
            throw new IllegalArgumentException("Please enter a valid number");
        }
        this.amount = amount;
    }

    public void setCategoryId(String categoryId) {
        if (categoryId == null || categoryId.trim().isEmpty()) {
            throw new IllegalArgumentException("Category must not be empty");
        }
        this.categoryId = categoryId;
    }
}