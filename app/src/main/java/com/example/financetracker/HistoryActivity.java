package com.example.financetracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

//import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoryActivity extends BaseActivity {

    private RecyclerView historyRecyclerView;
    private TransactionHistoryAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<TransactionModel> transactionList;
    private SharedPreferences sharedPreferences;
    private String userEmail;
    private RadioGroup historyFilterGroup;
    private RadioButton filterToday, filterWeek, filterMonth;
    private TextView noDataText;  // New TextView to show no data

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        ImageView backArrow = findViewById(R.id.backArrow);
        historyFilterGroup = findViewById(R.id.historyFilterGroup);
        filterToday = findViewById(R.id.filterToday);
        filterWeek = findViewById(R.id.filterWeek);
        filterMonth = findViewById(R.id.filterMonth);
        noDataText = findViewById(R.id.noDataText); // Initialize the no data view

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userEmail = sharedPreferences.getString("user_email", "");

        dbHelper = new DatabaseHelper(this);
        transactionList = dbHelper.getAllTransactions(userEmail);

        adapter = new TransactionHistoryAdapter(this, transactionList, dbHelper);
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        historyRecyclerView.setAdapter(adapter);

        toggleNoDataVisibility(transactionList);

        backArrow.setOnClickListener(v -> finish());

        historyFilterGroup.setOnCheckedChangeListener((group, checkedId) -> {
            String filterType = "all";
            if (checkedId == R.id.filterToday) {
                filterType = "today";
            } else if (checkedId == R.id.filterWeek) {
                filterType = "this week";
            } else if (checkedId == R.id.filterMonth) {
                filterType = "this month";
            }

            List<TransactionModel> filteredList = dbHelper.getTransactionsForFilter(userEmail, filterType);
            adapter.updateList(filteredList);
            toggleNoDataVisibility(filteredList);
        });
    }

    private void toggleNoDataVisibility(List<TransactionModel> list) {
        if (list == null || list.isEmpty()) {
            noDataText.setVisibility(View.VISIBLE);
            historyRecyclerView.setVisibility(View.GONE);
        } else {
            noDataText.setVisibility(View.GONE);
            historyRecyclerView.setVisibility(View.VISIBLE);
        }
    }
}
