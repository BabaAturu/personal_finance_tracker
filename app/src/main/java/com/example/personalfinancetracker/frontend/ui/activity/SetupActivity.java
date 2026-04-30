package com.example.personalfinancetracker.frontend.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.User;
import com.example.personalfinancetracker.backend.repository.FinanceRepository;
import com.example.personalfinancetracker.backend.utils.PreferenceManager;
import com.example.personalfinancetracker.MainActivity;

public class SetupActivity extends AppCompatActivity {

    private EditText etUserName;
    private FinanceRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        repository = FinanceRepository.getInstance(this);
        etUserName = findViewById(R.id.etUserName);

        findViewById(R.id.btnGetStarted).setOnClickListener(v -> {
            String name = etUserName.getText().toString().trim();
            if (!name.isEmpty()) {
                saveUserAndContinue(name);
            } else {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUserAndContinue(String name) {
        // Updated to 6 arguments: name, email, password, profileImagePath, joinDate, totalBalance
        User user = new User(name, name.toLowerCase().replace(" ", "") + "@example.com", "password", "", System.currentTimeMillis(), 0.0);
        repository.setUserProfile(user);
        
        // Save login state so splash screen skips login next time
        new PreferenceManager(this).setLoggedIn(true);
        
        Toast.makeText(this, "Welcome " + name + "!", Toast.LENGTH_SHORT).show();
        
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
