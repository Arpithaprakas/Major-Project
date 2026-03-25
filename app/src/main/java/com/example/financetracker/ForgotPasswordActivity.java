package com.example.financetracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

//import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends BaseActivity {

    EditText editTextEmail, editTextNewPassword;
    Button buttonReset;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        editTextEmail = findViewById(R.id.editTextEmailForgot);
        editTextNewPassword = findViewById(R.id.editTextNewPassword);
        buttonReset = findViewById(R.id.buttonResetPassword);
        dbHelper = new DatabaseHelper(this);

        buttonReset.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();
            String newPassword = editTextNewPassword.getText().toString().trim();

            if (email.isEmpty() || newPassword.isEmpty()) {
                ToastUtil.showToast(this, "Please fill all fields");
                return;
            }

            if (!dbHelper.checkUserExists(email)) {
                ToastUtil.showToast(this, "No user found with this email");
                return;
            }

            if (!isValidPassword(newPassword)) {
                ToastUtil.showToast(this, "Password must be at least 6 characters and include uppercase, lowercase, and digit");
                return;
            }

            boolean updated = dbHelper.updatePassword(email, newPassword);
            if (updated) {
                ToastUtil.showToast(this, "Password updated successfully");
                finish(); // return to login
            } else {
                ToastUtil.showToast(this, "Failed to update password");
            }
        });
    }

    // Password validation logic
    private boolean isValidPassword(String password) {
        return password.length() >= 6 &&
                password.matches(".*[A-Z].*") &&
                password.matches(".*[a-z].*") &&
                password.matches(".*\\d.*");
    }
}
