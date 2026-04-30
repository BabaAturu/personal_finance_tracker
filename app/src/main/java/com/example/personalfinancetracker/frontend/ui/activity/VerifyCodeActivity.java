package com.example.personalfinancetracker.frontend.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.personalfinancetracker.R;

public class VerifyCodeActivity extends AppCompatActivity {

    private int sentCode;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_code);

        sentCode = getIntent().getIntExtra("code", -1);
        userEmail = getIntent().getStringExtra("email");

        EditText etCode = findViewById(R.id.etCode);

        findViewById(R.id.btnVerify).setOnClickListener(v -> {
            String enteredCodeStr = etCode.getText().toString().trim();
            if (enteredCodeStr.isEmpty()) {
                Toast.makeText(this, "Please enter the code", Toast.LENGTH_SHORT).show();
                return;
            }

            int enteredCode = Integer.parseInt(enteredCodeStr);
            if (enteredCode == sentCode) {
                Toast.makeText(this, "Verification Successful", Toast.LENGTH_SHORT).show();
                // In a real app, you would proceed to "Reset Password" screen
                // For now, let's just go back to login or stay here
                finish();
            } else {
                Toast.makeText(this, "Invalid code. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}