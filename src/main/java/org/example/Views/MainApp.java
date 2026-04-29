package org.example.Views;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.example.Controllers.BudgetCycleController;
import org.example.Controllers.ExpenseController;
import org.example.Controllers.HistoryController;
import org.example.Controllers.TimeScheduler;
import org.example.Models.BudgetCycle;
import org.example.Repositories.SQLiteRepository;
import org.example.Models.Expense;
import org.example.database.DatabaseInitializer;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class MainApp extends Application {

    private SQLiteRepository repository;
    private BudgetCycleController budgetController;
    private ExpenseController expenseController;
    private TimeScheduler timeScheduler;
    private HistoryController historyController;

    private Stage primaryStage;
    private Scene splashScene;
    private Scene dashboardScene;
    private Scene historyScene;
    private Scene addExpenseScene;
    private Scene setupScene;

    // عناصر الداشبورد التي سيتم تحديثها ديناميكياً
    private Label lblSafeDailyLimitValue;
    private Label lblRemainingBalanceValue;
    private PieChart pieChart;
    private Label alertLabel;
    private Label confirmationLabel;
    private Button openAddPageBtn;
    private boolean journalingRecovered = false;

    @Override
    public void start(Stage stage) {

        // ================= INIT =================
        DatabaseInitializer.initialize();
        repository = new SQLiteRepository();

        // ربط الـ Controllers
        budgetController = new BudgetCycleController();
        expenseController = new ExpenseController(budgetController);
        timeScheduler = new TimeScheduler(budgetController);
        historyController = new HistoryController(repository);

        // Offline Local Data Persistence - US #10 (Restart Flow)
        // عند تشغيل التطبيق يتم محاولة استرجاع البيانات وعمل Journaling
        budgetController.handleOfflineRecovery();
        journalingRecovered = true; // Journaling restores state on restart

        // ================= 1. SPLASH SCREEN =================
        Text logoStart = new Text("Masroofy");
        logoStart.setFont(Font.font("Verdana", FontWeight.BOLD, FontPosture.ITALIC, 70));

        Stop[] stops = new Stop[]{
                new Stop(0, Color.web("#2ecc71")),
                new Stop(1, Color.web("#27ae60"))
        };

        logoStart.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE, stops));
        logoStart.setRotate(-10);
        logoStart.setEffect(new DropShadow(50, Color.web("#55efc4", 0.5)));

        Button enterBtn = new Button(">");
        enterBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 20px; -fx-background-radius: 50; -fx-cursor: hand;");

        VBox splashLayout = new VBox(20, logoStart, enterBtn);
        splashLayout.setAlignment(Pos.CENTER);
        splashLayout.setStyle("-fx-background-color: #1e272e;");

        splashScene = new Scene(splashLayout, 400, 600);

        // ================= 2. DASHBOARD =================
        Label dashLabel = new Label("Dashboard");
        dashLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-size: 30px; -fx-font-weight: bold;");

        // Labels لعرض الأرصدة (كما في US #10)
        Label lblSafeLimitText = new Label("Safe Daily Limit:");
        lblSafeLimitText.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 16px;");
        lblSafeDailyLimitValue = new Label("0.00");
        lblSafeDailyLimitValue.setStyle("-fx-text-fill: #2ecc71; -fx-font-size: 26px; -fx-font-weight: bold;");

        Label lblRemainingText = new Label("Remaining Balance:");
        lblRemainingText.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 16px;");
        lblRemainingBalanceValue = new Label("0.00");
        lblRemainingBalanceValue.setStyle("-fx-text-fill: #3498db; -fx-font-size: 26px; -fx-font-weight: bold;");

        VBox statsBox = new VBox(5, lblSafeLimitText, lblSafeDailyLimitValue, lblRemainingText, lblRemainingBalanceValue);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setStyle("-fx-background-color: #2c3e50; -fx-padding: 20; -fx-background-radius: 10;");
        statsBox.setMaxWidth(250);

        openAddPageBtn = new Button("Add Expense");
        openAddPageBtn.setPrefWidth(200);
        openAddPageBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-cursor: hand;");
        openAddPageBtn.setDisable(true);

        Button goToHistoryBtn = new Button("View History");
        goToHistoryBtn.setPrefWidth(200);
        goToHistoryBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-cursor: hand;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setPrefWidth(200);
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-cursor: hand;");

        Button setupCycleBtn = new Button("Set Up Cycle");
        setupCycleBtn.setPrefWidth(200);
        setupCycleBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 14px; -fx-cursor: hand;");
        setupCycleBtn.setOnAction(e -> stage.setScene(setupScene));

        // Pie Chart
        pieChart = new PieChart();
        pieChart.setPrefSize(280, 220);
        pieChart.setTitle("");
        pieChart.setLabelLineLength(20);
        pieChart.setLabelsVisible(true);
        pieChart.setClockwise(true);
        pieChart.setStyle("-fx-background-color: transparent; -fx-text-fill: white;");

        // Alert label
        alertLabel = new Label();
        alertLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #e67e22;");
        alertLabel.setWrapText(true);

        // Confirmation label
        confirmationLabel = new Label();
        confirmationLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #2ecc71;");
        confirmationLabel.setWrapText(true);

        VBox dashLayout = new VBox(15, dashLabel, statsBox, pieChart, alertLabel, confirmationLabel, openAddPageBtn, goToHistoryBtn, setupCycleBtn, logoutBtn);
        dashLayout.setAlignment(Pos.CENTER);
        dashLayout.setStyle("-fx-background-color: #1e272e;");

        dashboardScene = new Scene(dashLayout, 500, 700);

        // ================= 3. ADD EXPENSE PAGE =================
        Label addTitle = new Label("Add Expense");
        addTitle.setStyle("-fx-text-fill: #2ecc71; -fx-font-size: 25px; -fx-font-weight: bold;");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount");
        amountField.setMaxWidth(250);
        amountField.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: #ecf0f1; -fx-prompt-text-fill: #7f8c8d;");

        TextField categoryField = new TextField();
        categoryField.setPromptText("Enter category");
        categoryField.setMaxWidth(250);
        categoryField.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: #ecf0f1; -fx-prompt-text-fill: #7f8c8d;");

        DatePicker datePickerAdd = new DatePicker(LocalDate.now());
        datePickerAdd.setMaxWidth(250);
        datePickerAdd.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: #ecf0f1;");

        Label messageLabel = new Label("");
        messageLabel.setOpacity(0);
        messageLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");

        Button saveBtn = new Button("Save Expense");
        saveBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        saveBtn.setPrefWidth(250);

        Button backFromAddBtn = new Button("Back");
        backFromAddBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-cursor: hand;");
        backFromAddBtn.setPrefWidth(250);

        // Action الخاص بـ حفظ المصروف (US #10)
        saveBtn.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());
                String category = categoryField.getText();
                LocalDate date = datePickerAdd.getValue();

                if (category == null || category.isEmpty()) {
                    showTimedMessage(messageLabel, "Category is required!", "#e67e22");
                    return;
                }

                // US#2: captureExpenseData
                expenseController.captureExpenseData(amount, category, date);

                // تمرير العملية للـ Controller (بدلاً من الـ Repository مباشرة)
                String result = expenseController.logExpense(amount, category, date);

                if (result.equals("SAVED")) {
                    amountField.clear();
                    categoryField.clear();

                    // تحديث بيانات الداشبورد بعد العملية
                    updateDashboardData();

                    // Auto-redirect to dashboard with confirmation (US#2)
                    stage.setScene(dashboardScene);
                    showConfirmation("Saved Locally");
                } else if (result.startsWith("CRITICAL_ALERT:") || result.startsWith("THRESHOLD_ALERT:")) {
                    amountField.clear();
                    categoryField.clear();
                    updateDashboardData();
                    stage.setScene(dashboardScene);
                    String alertMsg = result.substring(result.indexOf(":") + 1);
                    showConfirmation("Saved Locally");
                    alertLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " +
                        (result.startsWith("CRITICAL_ALERT:") ? "#e74c3c" : "#e67e22") + ";");
                    alertLabel.setText(alertMsg);
                } else if (result.equals("AMOUNT_EXCEEDS_BALANCE")) {
                    showTimedMessage(messageLabel, "Amount exceeds remaining balance!", "#e74c3c");
                } else {
                    showTimedMessage(messageLabel, "Error saving data!", "#e74c3c");
                }

            } catch (NumberFormatException ex) {
                showTimedMessage(messageLabel, "Please enter a valid number.", "#e74c3c");
            }
        });

        VBox addLayout = new VBox(15, addTitle, amountField, categoryField, datePickerAdd, saveBtn, messageLabel, backFromAddBtn);
        addLayout.setAlignment(Pos.CENTER);
        addLayout.setStyle("-fx-background-color: #1e272e;");
        addExpenseScene = new Scene(addLayout, 400, 600);

        // ================= 4. HISTORY / FILTER PAGE =================
        Text historyTitle = new Text("Filter Expenses");
        historyTitle.setFont(Font.font("Verdana", FontWeight.BOLD, 25));
        historyTitle.setFill(Color.web("#2ecc71"));

        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.setPromptText("Select Category");
        categoryCombo.setPrefWidth(250);
        categoryCombo.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: #ecf0f1;");

        DatePicker startDatePicker = new DatePicker(LocalDate.now().minusMonths(1));
        startDatePicker.setPrefWidth(250);
        startDatePicker.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: #ecf0f1;");

        DatePicker endDatePicker = new DatePicker(LocalDate.now());
        endDatePicker.setPrefWidth(250);
        endDatePicker.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: #ecf0f1;");

        Button filterBtn = new Button("Load Data");
        filterBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        filterBtn.setPrefWidth(250);

        TextArea resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefHeight(250);
        resultArea.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: white;");

        Button backFromHistoryBtn = new Button("Back");
        backFromHistoryBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-cursor: hand;");
        backFromHistoryBtn.setPrefWidth(250);

        // US#7: Shortcut button for empty state
        Button logFirstExpenseBtn = new Button("Log your first expense");
        logFirstExpenseBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        logFirstExpenseBtn.setPrefWidth(250);
        logFirstExpenseBtn.setVisible(false);
        logFirstExpenseBtn.setOnAction(e -> stage.setScene(addExpenseScene));

        filterBtn.setOnAction(e -> {
            LocalDate start = startDatePicker.getValue();
            LocalDate end = endDatePicker.getValue();
            String selectedCat = categoryCombo.getValue();

            if (start != null && end != null) {
                // US#9: Use HistoryController.filterTransactions
                List<Expense> list = historyController.filterTransactions(selectedCat, start, end);
                StringBuilder sb = new StringBuilder();

                for (Expense ex : list) {
                    sb.append(ex.getCategory())
                            .append(" | ")
                            .append(ex.getAmount())
                            .append(" | ")
                            .append(ex.getDate())
                            .append("\n");
                }
                if (sb.length() > 0) {
                    resultArea.setText(sb.toString());
                    logFirstExpenseBtn.setVisible(false);
                } else {
                    resultArea.setText("No transactions found for the selected filter.");
                    logFirstExpenseBtn.setVisible(true);
                }
            }
        });

        VBox historyLayout = new VBox(15, historyTitle, categoryCombo, startDatePicker, endDatePicker, filterBtn, resultArea, logFirstExpenseBtn, backFromHistoryBtn);
        historyLayout.setAlignment(Pos.CENTER);
        historyLayout.setStyle("-fx-background-color: #1e272e; -fx-padding: 20;");
        historyScene = new Scene(historyLayout, 400, 600);

        // ================= NAVIGATION =================
        enterBtn.setOnAction(e -> {
            timeScheduler.triggerDailyRollover(); // US#5: Daily Rollover
            updateDashboardData(); // تحميل الداتا عند الدخول
            stage.setScene(dashboardScene);
            // US#10: Show journaling recovery confirmation
            if (journalingRecovered) {
                showConfirmation("State restored from last committed transaction. No data was lost.");
                journalingRecovered = false;
            }
        });

        openAddPageBtn.setOnAction(e -> stage.setScene(addExpenseScene));

        goToHistoryBtn.setOnAction(e -> {
            List<String> categories = repository.getAllCategories();
            categoryCombo.setItems(FXCollections.observableArrayList(categories));
            if (!categoryCombo.getItems().contains("All")) {
                categoryCombo.getItems().add(0, "All");
            }
            // US#7: Use HistoryController.getTransactionHistory
            List<Expense> allExpenses = historyController.getTransactionHistory();
            StringBuilder sb = new StringBuilder();
            for (Expense ex : allExpenses) {
                sb.append(ex.getCategory())
                        .append(" | ")
                        .append(ex.getAmount())
                        .append(" | ")
                        .append(ex.getDate())
                        .append("\n");
            }
            if (sb.length() > 0) {
                resultArea.setText(sb.toString());
                logFirstExpenseBtn.setVisible(false);
            } else {
                resultArea.setText("No Transactions Found");
                logFirstExpenseBtn.setVisible(true);
            }
            stage.setScene(historyScene);
        });

        backFromAddBtn.setOnAction(e -> {
            updateDashboardData();
            stage.setScene(dashboardScene);
        });
        backFromHistoryBtn.setOnAction(e -> stage.setScene(dashboardScene));
        logoutBtn.setOnAction(e -> {
            // US#11: Confirmation dialog before reset
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Reset Current Cycle");
            confirmAlert.setHeaderText("This will permanently delete all logs for this cycle. Continue?");
            confirmAlert.setContentText("Click OK to reset, or Cancel to go back.");
            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    budgetController.resetCurrentCycle();
                    updateDashboardData();
                    stage.setScene(splashScene);
                }
            });
        });

        // ================= STAGE =================
        // ================= 5. SETUP SCREEN (US#1) =================
        Label setupTitle = new Label("Initial Setup");
        setupTitle.setStyle("-fx-text-fill: #2ecc71; -fx-font-size: 25px; -fx-font-weight: bold;");

        TextField allowanceField = new TextField();
        allowanceField.setPromptText("Total Allowance (e.g. 500.00)");
        allowanceField.setMaxWidth(250);
        allowanceField.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: #ecf0f1; -fx-prompt-text-fill: #7f8c8d;");

        DatePicker setupStartDate = new DatePicker(LocalDate.now());
        setupStartDate.setPromptText("Start Date");
        setupStartDate.setMaxWidth(250);
        setupStartDate.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: #ecf0f1;");

        DatePicker setupEndDate = new DatePicker();
        setupEndDate.setPromptText("End Date");
        setupEndDate.setMaxWidth(250);
        setupEndDate.setStyle("-fx-control-inner-background: #2c3e50; -fx-text-fill: #ecf0f1;");

        Label setupErrorLabel = new Label();
        setupErrorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
        setupErrorLabel.setWrapText(true);

        String setupLabelStyle = "-fx-text-fill: white; -fx-font-size: 13px;";
        Label allowanceLabel = new Label("Total Allowance:"); allowanceLabel.setStyle(setupLabelStyle);
        Label startLabel = new Label("Start Date:"); startLabel.setStyle(setupLabelStyle);
        Label endLabel = new Label("End Date:"); endLabel.setStyle(setupLabelStyle);

        Button startCycleBtn = new Button("Start Cycle");
        startCycleBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        startCycleBtn.setPrefWidth(250);

        startCycleBtn.setOnAction(e -> {
            try {
                double allowance = Double.parseDouble(allowanceField.getText().trim());
                LocalDate start = setupStartDate.getValue();
                LocalDate end = setupEndDate.getValue();

                budgetController.initializeCycle(allowance, start, end);
                updateDashboardData();
                stage.setScene(dashboardScene);
            } catch (NumberFormatException ex) {
                setupErrorLabel.setText("Please enter a valid numeric amount.");
            } catch (IllegalArgumentException ex) {
                setupErrorLabel.setText(ex.getMessage());
            }
        });

        VBox setupLayout = new VBox(15, setupTitle, allowanceLabel, allowanceField, startLabel, setupStartDate, endLabel, setupEndDate, startCycleBtn, setupErrorLabel);
        setupLayout.setAlignment(Pos.CENTER);
        setupLayout.setStyle("-fx-background-color: #1e272e;");
        setupScene = new Scene(setupLayout, 400, 600);

        this.primaryStage = stage;

        stage.setTitle("Masroofy App");
        stage.setScene(splashScene);
        stage.show();
    }

    // ================= ميثود لتحديث الداشبورد بالبيانات =================
    private void updateDashboardData() {
        BudgetCycle cycle = budgetController.loadActiveCycle();

        if (cycle == null) {
            lblSafeDailyLimitValue.setText("0.00");
            lblRemainingBalanceValue.setText("0.00");
            openAddPageBtn.setDisable(true);
            pieChart.setData(FXCollections.observableArrayList());
            pieChart.setTitle("");
            alertLabel.setText("");
            confirmationLabel.setText("");
            return;
        }

        openAddPageBtn.setDisable(false);

        double safeLimit = budgetController.calculateSafeDailyLimit();
        double remaining = budgetController.getRemainingBalance();

        lblSafeDailyLimitValue.setText(String.format("%.2f", safeLimit));
        lblRemainingBalanceValue.setText(String.format("%.2f", remaining));

        // تغيير اللون للأحمر لو الميزانية تخطت الحد
        if (safeLimit < 0) {
            lblSafeDailyLimitValue.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 22px; -fx-font-weight: bold;");
        } else {
            lblSafeDailyLimitValue.setStyle("-fx-text-fill: #2ecc71; -fx-font-size: 22px; -fx-font-weight: bold;");
        }

        // Pie Chart (US#4)
        Map<String, Double> breakdown = budgetController.getCategoryBreakdown();
        double totalSpent = breakdown.values().stream().mapToDouble(Double::doubleValue).sum();

        if (totalSpent == 0) {
            pieChart.setData(FXCollections.observableArrayList());
            pieChart.setTitle("No data available. Log an expense to see your insights.");
            javafx.application.Platform.runLater(() -> {
                if (pieChart.lookup(".chart-title") != null)
                    pieChart.lookup(".chart-title").setStyle("-fx-text-fill: #ecf0f1;");
            });
        } else {
            pieChart.setTitle("Spending by Category");
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            double totalAllowance = cycle.getTotalBudget();
            for (Map.Entry<String, Double> entry : breakdown.entrySet()) {
                if (entry.getValue() > 0) {
                    double percentage = (entry.getValue() / totalSpent) * 100;
                    PieChart.Data slice = new PieChart.Data(
                        entry.getKey() + " (" + String.format("%.1f", percentage) + "%)",
                        entry.getValue()
                    );
                    pieChartData.add(slice);
                }
            }
            if (remaining > 0) {
                pieChartData.add(new PieChart.Data("Remaining (" + String.format("%.2f", remaining) + ")", remaining));
            }
            pieChart.setData(pieChartData);

            // Apply distinct colors per category after data is set
            javafx.application.Platform.runLater(() -> {
                String[] palette = {"#e74c3c", "#e67e22", "#2ecc71", "#3498db", "#9b59b6", "#1abc9c", "#f39c12", "#e84393", "#00cec9", "#6c5ce7"};
                int i = 0;
                for (Map.Entry<String, Double> entry : breakdown.entrySet()) {
                    if (entry.getValue() > 0 && i < pieChartData.size()) {
                        String color = palette[i % palette.length];
                        PieChart.Data d = pieChartData.get(i);
                        if (d.getNode() != null) {
                            d.getNode().setStyle("-fx-background-color: " + color + "; -fx-border-color: derive(" + color + ", -20%);");
                        }
                        i++;
                    }
                }
                if (remaining > 0 && i < pieChartData.size()) {
                    PieChart.Data d = pieChartData.get(i);
                    if (d.getNode() != null) {
                        d.getNode().setStyle("-fx-background-color: #bdc3c7; -fx-border-color: #95a5a6;");
                    }
                }
                // Make pie labels white
                for (javafx.scene.Node node : pieChart.lookupAll(".chart-pie-label")) {
                    node.setStyle("-fx-fill: white; -fx-font-size: 11px; -fx-font-weight: bold;");
                }
                // Make chart title white
                if (pieChart.lookup(".chart-title") != null) {
                    pieChart.lookup(".chart-title").setStyle("-fx-text-fill: #ecf0f1;");
                }
                // Make legend text white
                for (javafx.scene.Node node : pieChart.lookupAll(".chart-legend-item")) {
                    node.setStyle("-fx-text-fill: white;");
                }
            });
        }

        // Final Day warning (US#3)
        int remainingDays = budgetController.getRemainingDays();
        if (remainingDays == 1) {
            alertLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: red;");
            alertLabel.setText("Final Day — spend wisely!");
        } else {
            String alert = budgetController.checkThresholdAlert(cycle.getSpentAmount());
            if (alert != null) {
                alertLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #e67e22;");
                alertLabel.setText(alert);
            } else {
                alertLabel.setText("");
            }
        }
    }

    // ================= ميثود تأكيد الحفظ (US#2) =================
    private void showConfirmation(String message) {
        confirmationLabel.setText(message);
        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(3));
        pause.setOnFinished(e -> confirmationLabel.setText(""));
        pause.play();
    }

    // ================= ميثود إظهار الرسائل المؤقتة =================
    private void showTimedMessage(Label label, String text, String colorHex) {
        label.setText(text);
        label.setStyle("-fx-text-fill: " + colorHex + "; -fx-font-weight: bold;");

        FadeTransition fadeIn = new FadeTransition(Duration.millis(400), label);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), label);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setDelay(Duration.seconds(2));

        fadeIn.play();
        fadeIn.setOnFinished(e -> fadeOut.play());
    }

    public static void main(String[] args) {
        launch(args);
    }
}