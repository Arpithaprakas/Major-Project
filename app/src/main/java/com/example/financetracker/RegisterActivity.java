package com.example.financetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
//import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends BaseActivity {

    EditText emailEt, passwordEt, confirmPasswordEt,nameField;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        nameField = findViewById(R.id.editTextName);
        emailEt = findViewById(R.id.editEmail);
        passwordEt = findViewById(R.id.editPassword);
        confirmPasswordEt = findViewById(R.id.editConfirmPassword);

        TextView loginLink = findViewById(R.id.textLoginLink);

        dbHelper = new DatabaseHelper(this);

        findViewById(R.id.btnRegister).setOnClickListener(view -> registerUser());

        loginLink.setOnClickListener(view -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = nameField.getText().toString().trim();
        String email = emailEt.getText().toString().trim();
        String password = passwordEt.getText().toString().trim();
        String confirmPassword = confirmPasswordEt.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            ToastUtil.showToast(this, "Please fill all fields");
        } else if (!password.equals(confirmPassword)) {
            ToastUtil.showToast(this, "Passwords do not match");
        } else if (!isValidPassword(password)) {
            ToastUtil.showToast(this, "Password must be at least 6 characters and include uppercase, lowercase, and digit");
        } else if (dbHelper.checkUserExists(email)) {
            ToastUtil.showToast(this, "User already exists. Please login.");
        } else {
            boolean inserted = dbHelper.insertUser(name, email, password);
            if (inserted) {
                ToastUtil.showToast(this, "Registered successfully. Please login.");
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finish();
            } else {
                ToastUtil.showToast(this, "Registration failed");
            }
        }
    }

    // Password must be at least 6 characters, contain upper, lower, and number
    private boolean isValidPassword(String password) {
        return password.length() >= 6 &&
                password.matches(".*[A-Z].*") &&
                password.matches(".*[a-z].*") &&
                password.matches(".*\\d.*");
    }
}
