package com.example.financetracker;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

//import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GraphActivity extends BaseActivity {

    private PieChart pieChart;
    private LineChart lineChart;
    private RadioGroup filterRadioGroup;
    private TextView noDataTextView;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graph);

        pieChart = findViewById(R.id.pieChart);
        lineChart = findViewById(R.id.lineChart);
        filterRadioGroup = findViewById(R.id.filterGroup);
        noDataTextView = findViewById(R.id.noDataTextView);
        ImageView backArrow = findViewById(R.id.backArrow);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userEmail = prefs.getString("user_email", "");

        // Pie chart default: ALL expenses
        updatePieChart("all");

        // Line chart: Always show all data
        updateLineChart(dbHelper.getAllTransactions(userEmail));

        backArrow.setOnClickListener(v -> finish());

        filterRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selected = findViewById(checkedId);
            if (selected != null) {
                String filter = selected.getText().toString().toLowerCase();
                updatePieChart(filter);
            }
        });
    }

    private void updatePieChart(String filter) {
        List<TransactionModel> transactions;
        if (filter.equals("all")) {
            transactions = dbHelper.getAllTransactions(userEmail);
        } else {
            transactions = dbHelper.getTransactionsForFilter(userEmail, filter);
        }

        List<PieEntry> entries = new ArrayList<>();
        Map<String, Float> categoryTotals = new HashMap<>();

        for (TransactionModel t : transactions) {
            if ("expense".equalsIgnoreCase(t.getType())) {
                String category = t.getCategory();
                float amount = (float) t.getAmount();
                if (category != null && !category.isEmpty()) {
                    categoryTotals.put(category, categoryTotals.getOrDefault(category, 0f) + amount);
                }
            }
        }

        for (Map.Entry<String, Float> entry : categoryTotals.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        if (entries.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("No expense data to display.");
            noDataTextView.setVisibility(View.VISIBLE);
        } else {
            PieDataSet dataSet = new PieDataSet(entries, "Expenses");
            dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
            dataSet.setValueTextSize(14f);
            PieData data = new PieData(dataSet);
            pieChart.setData(data);
            pieChart.setCenterText("Expenses");
            pieChart.setUsePercentValues(true);
            pieChart.getDescription().setEnabled(false);
            pieChart.animateY(1000);
            pieChart.invalidate();
            noDataTextView.setVisibility(View.GONE);
        }
    }

    private void updateLineChart(List<TransactionModel> transactions) {
        Map<String, Float> incomeMap = new HashMap<>();
        Map<String, Float> expenseMap = new HashMap<>();
        Map<String, Float> savingsMap = new HashMap<>();
        Set<String> allDates = new HashSet<>();

        for (TransactionModel t : transactions) {
            String date = t.getDate();
            float amount = (float) t.getAmount();
            allDates.add(date);

            switch (t.getType().toLowerCase()) {
                case "income":
                    incomeMap.put(date, incomeMap.getOrDefault(date, 0f) + amount);
                    break;
                case "expense":
                    expenseMap.put(date, expenseMap.getOrDefault(date, 0f) + amount);
                    break;
                case "savings":
                    savingsMap.put(date, savingsMap.getOrDefault(date, 0f) + amount);
                    break;
            }
        }

        List<String> sortedDates = new ArrayList<>(allDates);
        Collections.sort(sortedDates);

        List<Entry> incomeEntries = new ArrayList<>();
        List<Entry> expenseEntries = new ArrayList<>();
        List<Entry> savingsEntries = new ArrayList<>();

        for (int i = 0; i < sortedDates.size(); i++) {
            String date = sortedDates.get(i);
            incomeEntries.add(new Entry(i, incomeMap.getOrDefault(date, 0f)));
            expenseEntries.add(new Entry(i, expenseMap.getOrDefault(date, 0f)));
            savingsEntries.add(new Entry(i, savingsMap.getOrDefault(date, 0f)));
        }

        LineDataSet incomeSet = new LineDataSet(incomeEntries, "Income");
        incomeSet.setColor(Color.GREEN);
        incomeSet.setLineWidth(2f);

        LineDataSet expenseSet = new LineDataSet(expenseEntries, "Expense");
        expenseSet.setColor(Color.RED);
        expenseSet.setLineWidth(2f);

        LineDataSet savingsSet = new LineDataSet(savingsEntries, "Savings");
        savingsSet.setColor(Color.BLUE);
        savingsSet.setLineWidth(2f);

        LineData lineData = new LineData(incomeSet, expenseSet, savingsSet);
        lineChart.setData(lineData);
        lineChart.getDescription().setEnabled(false);
        lineChart.animateX(1000);

        // Add date labels on X-axis
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setGranularity(1f);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(sortedDates));
        xAxis.setLabelRotationAngle(45f);

        lineChart.invalidate();
    }
}
