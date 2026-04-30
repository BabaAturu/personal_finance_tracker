package com.example.personalfinancetracker.frontend.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.database.AppDatabase;
import com.example.personalfinancetracker.backend.model.User;
import com.example.personalfinancetracker.backend.utils.PreferenceManager;
import com.bumptech.glide.Glide;
import java.util.concurrent.Executors;

public class GoogleConfirmActivity extends AppCompatActivity {

    private String name, email, photoUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_google_confirm);

        name = getIntent().getStringExtra("name");
        email = getIntent().getStringExtra("email");
        photoUrl = getIntent().getStringExtra("photoUrl");

        TextView tvUserName = findViewById(R.id.tvUserName);
        TextView tvUserEmail = findViewById(R.id.tvUserEmail);
        TextView tvUserEmailDetail = findViewById(R.id.tvUserEmailDetail);
        ImageView ivUserPhoto = findViewById(R.id.ivUserPhoto);

        tvUserName.setText(name);
        tvUserEmail.setText(email);
        tvUserEmailDetail.setText(email);

        if (photoUrl != null && !photoUrl.isEmpty()) {
            Glide.with(this).load(photoUrl).circleCrop().into(ivUserPhoto);
        }

        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());

        findViewById(R.id.btnContinue).setOnClickListener(v -> {
            completeLogin();
        });
    }

    private void completeLogin() {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            db.userDao().deleteAll();
            
            User googleUser = new User(
                name != null ? name : "Google User",
                email,
                "google_auth",
                photoUrl != null ? photoUrl : "",
                System.currentTimeMillis(),
                0.0
            );
            db.userDao().setUserProfile(googleUser);

            runOnUiThread(() -> {
                new PreferenceManager(this).setLoggedIn(true);
                Toast.makeText(this, "Welcome " + name, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        });
    }
}