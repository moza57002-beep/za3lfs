package org.example.Views;

import org.example.Controllers.HistoryController;
import org.example.Models.Expense;
import org.example.Repositories.SQLiteRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class HistoryForm {

    private final HistoryController controller;

    public HistoryForm() {
        // بنربط الـ View بالـ Controller ونحقن الـ Repository
        controller = new HistoryController(new SQLiteRepository());
    }

    // دي بتمثل: tap filter + select category/date
    public void showFilterUI() {

        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Filter Transactions ===");

        System.out.print("Enter Category (or leave empty): ");
        String category = scanner.nextLine();

        System.out.print("Enter Start Date (YYYY-MM-DD): ");
        LocalDate startDate = LocalDate.parse(scanner.nextLine());

        System.out.print("Enter End Date (YYYY-MM-DD): ");
        LocalDate endDate = LocalDate.parse(scanner.nextLine());

        onFilterClicked(category, startDate, endDate);
    }

    // دي بتمثل call من View → Controller
    public void onFilterClicked(String category,
                                LocalDate startDate,
                                LocalDate endDate) {

        List<Expense> result =
                controller.filterTransactions(category, startDate, endDate);

        if (result.isEmpty()) {
            displayNoTransactionsMessage();
        } else {
            displayTransactions(result);
        }
    }

    // عرض النتائج
    private void displayTransactions(List<Expense> list) {

        System.out.println("\n=== Transactions ===");

        for (Expense e : list) {
            System.out.println(
                    "Category: " + e.getCategory() +
                            " | Amount: " + e.getAmount() +
                            " | Date: " + e.getDate()
            );
        }
    }

    // حالة no data (alt في الـ diagram)
    private void displayNoTransactionsMessage() {
        System.out.println("\nNo transactions found for the selected filter.");
    }
}