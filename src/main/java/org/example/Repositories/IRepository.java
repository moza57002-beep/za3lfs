package org.example.Repositories;

import org.example.Models.BudgetCycle;
import org.example.Models.Expense;

import java.time.LocalDate;
import java.util.List;

public interface IRepository {

    BudgetCycle loadActiveCycle();
    void saveCycle(BudgetCycle cycle);
    void updateCycle(BudgetCycle cycle);

    void saveTransaction(Expense expense);

    List<Expense> getTransactionsByDate(LocalDate startDate, LocalDate endDate);
    List<Expense> getAllTransactions();

    double getTotalSpent();
    double getTotalExpenses();
    double getTotalExpensesByDate(LocalDate startDate, LocalDate endDate);

    void deleteAllTransactions();

    void handleJournaling();
}