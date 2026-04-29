package org.example.Controllers;

public class TimeScheduler {

    private BudgetCycleController budgetController;

    public TimeScheduler(BudgetCycleController budgetController) {
        this.budgetController = budgetController;
    }

    public void triggerDailyRollover() {
        budgetController.calculateSafeDailyLimit();
    }
}
