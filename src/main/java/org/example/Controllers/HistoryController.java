package org.example.Controllers;

import org.example.Models.Expense;
import org.example.Repositories.IRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class HistoryController {

    private final IRepository repository;

    // Constructor Injection
    public HistoryController(IRepository repository) {
        this.repository = repository;
    }

    // US#7: Get all transaction history for current cycle
    public List<Expense> getTransactionHistory() {
        return repository.getAllTransactions();
    }

    // US#9: الفنكشن الأساسية اللي جاية من الـ Sequence Diagram
    public List<Expense> filterTransactions(String category,
                                            LocalDate startDate,
                                            LocalDate endDate) {

        // 1. نجيب كل الترانزاكشنز في الرينج
        List<Expense> transactions =
                repository.getTransactionsByDate(startDate, endDate);

        // 2. نفلتر حسب الكاتيجوري (لو المستخدم مختار كاتيجوري)
        List<Expense> filtered = transactions.stream()
                .filter(t -> category == null || category.isEmpty()
                        || category.equals("All")
                        || t.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());

        return filtered;
    }
}