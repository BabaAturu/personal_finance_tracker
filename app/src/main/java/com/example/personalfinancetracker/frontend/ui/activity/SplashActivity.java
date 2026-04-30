package com.example.personalfinancetracker.frontend.ui.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.repository.FinanceRepository;
import com.example.personalfinancetracker.backend.utils.PreferenceManager;

import java.util.ArrayList;
import java.util.List;

public class SplashActivity extends BaseActivity {

    private final ActivityResultLauncher<String[]> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                startAppLogic();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Ensure default categories exist and apply any due recurring transactions
        FinanceRepository repository = FinanceRepository.getInstance(this);
        repository.checkAndEnsureDefaultCategories();
        repository.checkAndApplyRecurringTransactions();

        checkAndRequestPermissions();
    }

    private void checkAndRequestPermissions() {
        List<String> permissions = new ArrayList<>();
        permissions.add(Manifest.permission.RECEIVE_SMS);
        permissions.add(Manifest.permission.READ_SMS);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        List<String> listPermissionsNeeded = new ArrayList<>();
        for (String perm : permissions) {
            if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                listPermissionsNeeded.add(perm);
            }
        }

        if (!listPermissionsNeeded.isEmpty()) {
            requestPermissionLauncher.launch(listPermissionsNeeded.toArray(new String[0]));
        } else {
            startAppLogic();
        }
    }

    private void startAppLogic() {
        View logoContainer = findViewById(R.id.cvSplashLogo);
        View appName = findViewById(R.id.tvSplashName);

        ScaleAnimation scaleAnim = new ScaleAnimation(
                0.0f, 1.0f,
                0.0f, 1.0f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        scaleAnim.setDuration(1500);
        scaleAnim.setFillAfter(true);

        if (logoContainer != null) logoContainer.startAnimation(scaleAnim);

        if (appName != null) {
            appName.animate().alpha(1.0f).setDuration(1200).setStartDelay(800);
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            PreferenceManager pm = new PreferenceManager(this);
            if (pm.isLoggedIn()) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();
        }, 3000);
    }
}
