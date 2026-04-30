package com.example.personalfinancetracker.frontend.ui.activity;

import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;
import com.example.personalfinancetracker.backend.utils.LocaleHelper;

public class BaseActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase));
    }
}