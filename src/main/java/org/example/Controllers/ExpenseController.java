package org.example.Controllers;

import org.example.Models.Expense;
import org.example.Repositories.IRepository;
import org.example.Repositories.SQLiteRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

public class ExpenseController {

    private IRepository repository = new SQLiteRepository();
    private BudgetCycleController budgetController;

    public ExpenseController(BudgetCycleController budgetController) {
        this.budgetController = budgetController;
    }

    public Map<String, Object> captureExpenseData(double amount, String category, LocalDate date) {
        return Map.of("amount", amount, "category", category, "date", date);
    }

    public String logExpense(double amount, String category, LocalDate date) {
        try {
            double remaining = budgetController.getRemainingBalance();
            if (amount > remaining) {
                return "AMOUNT_EXCEEDS_BALANCE";
            }
            Expense expense = new Expense(null, "1", (float) amount, category, LocalDateTime.now(), "");
            repository.saveTransaction(expense);
            budgetController.updateAfterExpense(amount);

            // US#2: calculateSafeDailyLimit and getCategoryBreakdown after save
            budgetController.calculateSafeDailyLimit();
            budgetController.getCategoryBreakdown();

            // US#6: checkThresholdAlert after save
            double totalSpent = budgetController.loadActiveCycle().getSpentAmount();
            String alert = budgetController.checkThresholdAlert(totalSpent);

            if (alert != null && alert.contains("exhausted")) {
                return "CRITICAL_ALERT:" + alert;
            } else if (alert != null) {
                return "THRESHOLD_ALERT:" + alert;
            }
            return "SAVED";
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR";
        }
    }
}