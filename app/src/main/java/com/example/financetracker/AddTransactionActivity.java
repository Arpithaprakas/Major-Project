package com.example.financetracker;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.*;
//import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddTransactionActivity extends BaseActivity {

    EditText editAmount, editDescription;
    RadioGroup typeRadioGroup;
    Button btnDate, btnAdd;
    ImageView backArrow;
    String selectedDate = "";
    DatabaseHelper dbHelper;
    String userEmail;
    ExecutorService executorService;
    Handler mainHandler;

    //@Override
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        editAmount = findViewById(R.id.editAmount);
        editDescription = findViewById(R.id.editDescription);
        typeRadioGroup = findViewById(R.id.typeRadioGroup);
        btnDate = findViewById(R.id.btnDate);
        btnAdd = findViewById(R.id.btnAdd);
        backArrow = findViewById(R.id.backArrow);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userEmail = prefs.getString("user_email", "");

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        // ✅ Properly initialize selectedDate to today's date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(Calendar.getInstance().getTime());
        btnDate.setText(selectedDate);

        btnDate.setOnClickListener(v -> showDatePicker());
        btnAdd.setOnClickListener(v -> addTransaction());
        backArrow.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    Calendar pickedDate = Calendar.getInstance();
                    pickedDate.set(year1, month1, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    selectedDate = sdf.format(pickedDate.getTime());
                    btnDate.setText(selectedDate);
                }, year, month, day);
        dialog.show();
    }

    private void addTransaction() {
        String amountStr = editAmount.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        int selectedId = typeRadioGroup.getCheckedRadioButtonId();

        if (amountStr.isEmpty() || description.isEmpty() || selectedId == -1 || selectedDate.isEmpty()) {
            ToastUtil.showToast(this, "Please fill all fields");// Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        String type = ((RadioButton) findViewById(selectedId)).getText().toString();

        btnAdd.setEnabled(false);
        btnAdd.setText("Saving...");

        fetchCategoryFromBackend(description, category -> {
            boolean inserted = dbHelper.insertTransaction(userEmail, description, amount, type, category, selectedDate);
            btnAdd.setEnabled(true);
            btnAdd.setText("Add");

            if (inserted) {
                ToastUtil.showToast(AddTransactionActivity.this, "Transaction Saved");// Toast.LENGTH_SHORT).show();
                finish();
            } else {
                ToastUtil.showToast(AddTransactionActivity.this, "Failed to Save");// Toast.LENGTH_SHORT).show();
            }
        });
    }

    private interface CategoryCallback {
        void onCategoryReceived(String category);
    }

    private void fetchCategoryFromBackend(String description, CategoryCallback callback) {
        executorService.execute(() -> {
            String category = "Others";
            try {
                URL url = new URL("http://10.0.2.2:5000/categorize");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("text", description);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.toString().getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    try (InputStream is = conn.getInputStream();
                         BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) sb.append(line);

                        JSONObject response = new JSONObject(sb.toString());
                        category = response.optString("category", "Others");
                        Log.d("CategoryDebug", "Received category: " + category);
                    }
                } else {
                    Log.e("CategoryDebug", "Failed to connect to Flask backend. Response code: " + responseCode);
                }

            } catch (Exception e) {
                Log.e("CategoryDebug", "Error while connecting to backend", e);
            }

            String finalCategory = category;
            mainHandler.post(() -> callback.onCategoryReceived(finalCategory));
        });
    }
}
