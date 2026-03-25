package com.example.financetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.List;
//import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends BaseActivity {

    TextView welcomeText, balanceText, incomeText, expenseText, savingsText;
    ImageView navHome, navHistory, navAdd, navAnalysis, navSettings;

    TextView healthScoreValue, healthMessage;


    DatabaseHelper dbHelper;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Get logged-in user from shared preferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userEmail = prefs.getString("user_email", null);
        String userName = prefs.getString("user_name","User");


        if (userEmail == null) {
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // Initialize views
        welcomeText = findViewById(R.id.textWelcome);
        balanceText = findViewById(R.id.textTotalBalance);
        incomeText = findViewById(R.id.textIncome);
        expenseText = findViewById(R.id.textExpense);
        savingsText = findViewById(R.id.textSavings);

        healthScoreValue = findViewById(R.id.healthScoreValue);
        healthMessage = findViewById(R.id.healthMessage);


        navHome = findViewById(R.id.navHome);
        navHistory = findViewById(R.id.navHistory);
        navAdd = findViewById(R.id.navAdd);
        navAnalysis = findViewById(R.id.navAnalysis);
        navSettings = findViewById(R.id.navSettings);

        dbHelper = new DatabaseHelper(this);

        // Set welcome text
        welcomeText.setText("Welcome \n" + userName + "!");

        // Load data
        loadUserData();

        // Navigation
        navHome.setOnClickListener(v -> {});
        navHistory.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, HistoryActivity.class)));
        navAdd.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, AddTransactionActivity.class)));
        navAnalysis.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, GraphActivity.class)));
        navSettings.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, SettingsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData(); // Refresh totals when activity resumes
    }

    private void loadUserData() {
        double income = 0, expense = 0, savings = 0;

        List<TransactionModel> transactions = dbHelper.getAllTransactions(userEmail);
        for (TransactionModel transaction : transactions) {
            String type = transaction.getType();
            double amount = transaction.getAmount();

            if (type.equalsIgnoreCase("Income")) {
                income += amount;
            } else if (type.equalsIgnoreCase("Expense")) {
                expense += amount;
            } else if (type.equalsIgnoreCase("Savings")) {
                savings += amount;
            }
        }

        double balance = income - expense + savings;

        balanceText.setText("₹" + String.format("%.2f", balance));
        incomeText.setText("₹" + String.format("%.2f", income));
        expenseText.setText("₹" + String.format("%.2f", expense));
        savingsText.setText("₹" + String.format("%.2f", savings));


        // === Financial Health Score Logic (Improved) ===
        int score;
        String message;

        if (income <= 0.0) {
            score = 0;
            message = "🔘 No data yet. Add some transactions to get your score!";
        } else {
            double savingsRatio = savings / income;
            double expenseRatio = expense / income;

            // Cap ratio values
            savingsRatio = Math.min(savingsRatio, 1.0);
            expenseRatio = Math.min(expenseRatio, 1.0);

            // Score parts
            int savingsScore = (int) (savingsRatio * 40);   // Max 40
            int expenseScore = (int) ((1.0 - expenseRatio) * 40);  // Less expense = better score

            score = savingsScore + expenseScore + 20; // base for consistency, not bonus

            // Clamp 0–100
            score = Math.max(0, Math.min(100, score));

            // Message
            if (score >= 80) {
                message = "🟢 Excellent! You're managing finances very well.";
            } else if (score >= 60) {
                message = "🟡 Good! Try saving a bit more.";
            } else if (score >= 40) {
                message = "🟠 Average. Reduce expenses and increase savings.";
            } else {
                message = "🔴 Poor! Spend wisely and start saving.";
            }
        }

        healthScoreValue.setText("Score: " + score);
        healthMessage.setText(message);


    }
}