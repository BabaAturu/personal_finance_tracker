package com.example.personalfinancetracker.frontend.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.database.AppDatabase;
import com.example.personalfinancetracker.backend.model.User;
import java.util.Random;
import java.util.concurrent.Executors;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        EditText etEmail = findViewById(R.id.etEmail);

        findViewById(R.id.tvWait).setOnClickListener(v -> finish());

        findViewById(R.id.btnSendReset).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!email.endsWith("@gmail.com")) {
                Toast.makeText(this, "Please use a valid @gmail.com address", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                AppDatabase db = AppDatabase.getInstance(this);
                User user = db.userDao().getUserByEmail(email);
                
                if (user != null) {
                    // Generate 6 digit code
                    int code = 100000 + new Random().nextInt(900000);
                    
                    runOnUiThread(() -> {
                        // In a real app, you would send this via an email API.
                        // Here we simulate sending and navigate to verification screen.
                        Toast.makeText(this, "Verification code sent to " + email, Toast.LENGTH_SHORT).show();
                        
                        // Show the code in a Toast for testing/demo purposes as requested
                        Toast.makeText(this, "DEMO CODE: " + code, Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(this, VerifyCodeActivity.class);
                        intent.putExtra("email", email);
                        intent.putExtra("code", code);
                        startActivity(intent);
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Email not found in our system", Toast.LENGTH_SHORT).show());
                }
            });
        });
    }
}