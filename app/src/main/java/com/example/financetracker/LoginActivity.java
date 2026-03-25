package com.example.financetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
//import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends BaseActivity {

    EditText editTextEmail, editTextPassword;
    Button buttonLogin;
    TextView textRegisterRedirect, textForgotPassword;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editTextEmail = findViewById(R.id.editTextEmailLogin);
        editTextPassword = findViewById(R.id.editTextPasswordLogin);
        buttonLogin = findViewById(R.id.buttonLogin);
        textRegisterRedirect = findViewById(R.id.textRegisterRedirect);
        textForgotPassword = findViewById(R.id.textForgotPassword);

        dbHelper = new DatabaseHelper(this);

        buttonLogin.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                ToastUtil.showToast(this, "Please enter both email and password");
                return;
            }

            if (!isValidPassword(password)) {
                ToastUtil.showToast(this, "Password must be at least 6 characters and include uppercase, lowercase, and digit");
                return;
            }

            if (dbHelper.validateUser(email, password)) {
                // Fetch user name from database
                String name = dbHelper.getUserName(email); // You must have added this method in DBHelper

                SharedPreferences preferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = preferences.edit();
                editor.putString("user_email", email);
                editor.putString("user_name", name);  // Save name as well
                editor.putBoolean("isLoggedIn", true);
                editor.apply();

                ToastUtil.showToast(this, "Login Successful");

                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            } else {
                ToastUtil.showToast(this, "Invalid credentials");
            }
        });

        textRegisterRedirect.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        textForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));
    }

    // Password validator
    private boolean isValidPassword(String password) {
        return password.length() >= 6 &&
                password.matches(".*[A-Z].*") &&
                password.matches(".*[a-z].*") &&
                password.matches(".*\\d.*");
    }
}
