package com.example.financetracker;

//import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AlertDialog;
//import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends BaseActivity {

    LinearLayout changePasswordLayout, appInfoLayout, contactUsLayout, logoutLayout;
    ImageView backArrow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Find views
        backArrow = findViewById(R.id.backArrow);
        changePasswordLayout = findViewById(R.id.changePasswordLayout);
        appInfoLayout = findViewById(R.id.appInfoLayout);
        contactUsLayout = findViewById(R.id.contactUsLayout);
        logoutLayout = findViewById(R.id.logoutLayout);

        // Back Arrow Click
        backArrow.setOnClickListener(v -> onBackPressed());

        // Change Password Click
        changePasswordLayout.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, ChangePasswordActivity.class);
            startActivity(intent);
        });

        // App Info Click
        appInfoLayout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("App Info")
                    .setMessage("Smart Personal Finance Tracker\nVersion 1.0\n© 2025")
                    .setPositiveButton("OK", null)
                    .show();
        });

        // Contact Us Click
        contactUsLayout.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                    "mailto", "support@financeapp.com", null));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Finance App Support");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Hello, I need help with...");
            startActivity(Intent.createChooser(emailIntent, "Send email..."));
        });

        // Logout Click
        logoutLayout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Log out")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        // Clear shared preferences
                        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.clear();
                        editor.apply();

                        startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }
}
