package com.example.financetracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

//import androidx.appcompat.app.AppCompatActivity;

public class ChangePasswordActivity extends BaseActivity {

    EditText currentPasswordInput, newPasswordInput, confirmPasswordInput;
    Button changePasswordBtn;
    DatabaseHelper dbHelper;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        currentPasswordInput = findViewById(R.id.currentPasswordInput);
        newPasswordInput = findViewById(R.id.newPasswordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        changePasswordBtn = findViewById(R.id.changePasswordBtn);

        dbHelper = new DatabaseHelper(this);

        SharedPreferences preferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userEmail = preferences.getString("user_email", null);

        changePasswordBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String currentPass = currentPasswordInput.getText().toString().trim();
                String newPass = newPasswordInput.getText().toString().trim();
                String confirmPass = confirmPasswordInput.getText().toString().trim();

                if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                    ToastUtil.showToast(ChangePasswordActivity.this, "All fields are required");
                    return;
                }

                if (!dbHelper.validateUser(userEmail, currentPass)) {
                    ToastUtil.showToast(ChangePasswordActivity.this, "Current password is incorrect");
                    return;
                }

                if (!newPass.equals(confirmPass)) {
                    ToastUtil.showToast(ChangePasswordActivity.this, "Passwords do not match");
                    return;
                }

                if (!isValidPassword(newPass)) {
                    ToastUtil.showToast(ChangePasswordActivity.this, "Password must be at least 6 characters and include uppercase, lowercase, and digit");
                    return;
                }

                boolean updated = dbHelper.updatePassword(userEmail, newPass);
                if (updated) {
                    ToastUtil.showToast(ChangePasswordActivity.this, "Password changed successfully");
                    finish();
                } else {
                    ToastUtil.showToast(ChangePasswordActivity.this, "Failed to update password");
                }
            }
        });
    }

    // Password validation
    private boolean isValidPassword(String password) {
        return password.length() >= 6 &&
                password.matches(".*[A-Z].*") &&
                password.matches(".*[a-z].*") &&
                password.matches(".*\\d.*");
    }
}
