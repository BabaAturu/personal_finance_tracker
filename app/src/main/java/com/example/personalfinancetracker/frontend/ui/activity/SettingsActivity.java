package com.example.personalfinancetracker.frontend.ui.activity;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.os.LocaleListCompat;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.repository.FinanceRepository;
import com.example.personalfinancetracker.backend.utils.PreferenceManager;
import com.example.personalfinancetracker.backend.utils.ReminderScheduler;
import java.io.OutputStream;
import java.util.List;
import java.util.Locale;

public class SettingsActivity extends BaseActivity {

    private TextView tvCurrentCurrency, tvCurrentLanguage, tvReminderTime;
    private SwitchCompat switchSecurity, switchHideBalance, switchDarkMode, switchReminder;
    private PreferenceManager prefManager;
    private FinanceRepository repository;

    private final ActivityResultLauncher<Intent> createDocumentLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    writeCsvToUri(result.getData().getData());
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefManager = new PreferenceManager(this);
        repository = FinanceRepository.getInstance(this);
        initViews();
        loadPreferences();
        setupInteractivity();
    }

    private void initViews() {
        tvCurrentCurrency = findViewById(R.id.tvCurrentCurrency);
        tvCurrentLanguage = findViewById(R.id.tvCurrentLanguage);
        tvReminderTime = findViewById(R.id.tvReminderTime);
        switchSecurity = findViewById(R.id.switchSecurity);
        switchHideBalance = findViewById(R.id.switchHideBalance);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        switchReminder = findViewById(R.id.switchReminder);
    }

    private void loadPreferences() {
        tvCurrentCurrency.setText(prefManager.getCurrency());
        tvCurrentLanguage.setText(prefManager.getLanguage().equals("am") ? "Amharic (አማርኛ)" : "English");
        switchSecurity.setChecked(prefManager.isSecurityEnabled());
        switchHideBalance.setChecked(prefManager.isBalanceHidden());
        switchDarkMode.setChecked(prefManager.isDarkMode());
        switchReminder.setChecked(prefManager.isReminderEnabled());
        updateReminderTimeText(prefManager.getReminderHour(), prefManager.getReminderMinute());
    }

    private void setupInteractivity() {
        // Premium Click
        if (findViewById(R.id.btnGoPremium) != null) {
            findViewById(R.id.btnGoPremium).setOnClickListener(v -> {
                Intent intent = new Intent(this, PremiumActivity.class);
                startActivity(intent);
            });
        }

        findViewById(R.id.btnSelectCurrency).setOnClickListener(v -> showCurrencyDialog());
        findViewById(R.id.btnSelectLanguage).setOnClickListener(v -> showLanguageDialog());
        findViewById(R.id.btnSetReminderTime).setOnClickListener(v -> showTimePickerDialog());

        switchSecurity.setOnCheckedChangeListener((v, isChecked) -> prefManager.setSecurityEnabled(isChecked));
        switchHideBalance.setOnCheckedChangeListener((v, isChecked) -> prefManager.setHideBalance(isChecked));
        
        switchDarkMode.setOnCheckedChangeListener((v, isChecked) -> {
            prefManager.setDarkMode(isChecked);
            AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        switchReminder.setOnCheckedChangeListener((v, isChecked) -> {
            prefManager.setReminderEnabled(isChecked);
            if (isChecked) {
                ReminderScheduler.scheduleDaily(this, prefManager.getReminderHour(), prefManager.getReminderMinute());
            } else {
                ReminderScheduler.cancel(this);
            }
        });

        findViewById(R.id.btnBackup).setOnClickListener(v -> startExportProcess());
        findViewById(R.id.btnClearData).setOnClickListener(v -> showDeleteConfirmDialog());
        
        if (findViewById(R.id.btnHelpSupport) != null) {
            findViewById(R.id.btnHelpSupport).setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:support@personalfinancetracker.com"));
                startActivity(Intent.createChooser(intent, "Send Email"));
            });
        }
        
        findViewById(R.id.btnAbout).setOnClickListener(v -> showAboutDialog());
    }

    private void showLanguageDialog() {
        String[] options = {"English", "Amharic (አማርኛ)"};
        String[] codes = {"en", "am"};
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.language))
                .setItems(options, (d, w) -> {
                    String selectedLang = codes[w];
                    prefManager.setLanguage(selectedLang);
                    
                    // Use modern AppCompatDelegate to set locales (Android 13+ support)
                    LocaleListCompat appLocale = LocaleListCompat.forLanguageTags(selectedLang);
                    AppCompatDelegate.setApplicationLocales(appLocale);
                    
                    // The activity will be recreated automatically, but we restart app for consistency
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }).show();
    }

    private void showTimePickerDialog() {
        new TimePickerDialog(this, (view, hour, minute) -> {
            prefManager.setReminderTime(hour, minute);
            updateReminderTimeText(hour, minute);
            if (prefManager.isReminderEnabled()) {
                ReminderScheduler.scheduleDaily(this, hour, minute);
            }
        }, prefManager.getReminderHour(), prefManager.getReminderMinute(), false).show();
    }

    private void updateReminderTimeText(int hour, int minute) {
        String amPm = (hour >= 12) ? "PM" : "AM";
        int hour12 = (hour > 12) ? hour - 12 : (hour == 0 ? 12 : hour);
        tvReminderTime.setText(String.format(Locale.getDefault(), "%02d:%02d %s", hour12, minute, amPm));
    }

    private void startExportProcess() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, "finance_report.csv");
        createDocumentLauncher.launch(intent);
    }

    private void writeCsvToUri(Uri uri) {
        new Thread(() -> {
            try {
                List<Transaction> transactions = repository.getAllTransactionsSync();
                StringBuilder csv = new StringBuilder("Date,Category,Title,Amount,Type\n");
                for (Transaction t : transactions) {
                    csv.append(t.getDate()).append(",")
                       .append(t.getCategory()).append(",")
                       .append(t.getTitle()).append(",")
                       .append(t.getAmount()).append(",")
                       .append(t.isIncome() ? "Income" : "Expense").append("\n");
                }
                try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                    if (os != null) {
                        os.write(csv.toString().getBytes());
                        runOnUiThread(() -> Toast.makeText(this, "Export Successful", Toast.LENGTH_SHORT).show());
                    }
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Export Failed", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showCurrencyDialog() {
        String[] options = {"USD ($)", "ETB (ብር)", "EUR (€)"};
        String[] symbols = {"$", "ETB", "€"};
        new AlertDialog.Builder(this).setTitle(getString(R.string.currency)).setItems(options, (d, w) -> {
            prefManager.setCurrency(symbols[w]);
            tvCurrentCurrency.setText(symbols[w]);
            Toast.makeText(this, R.string.currency_updated, Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void showDeleteConfirmDialog() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.clear_all_data)
            .setMessage(R.string.clear_all_data_msg)
            .setPositiveButton(R.string.sure, (d, w) -> {
                repository.clearAllData();
                Toast.makeText(this, R.string.data_cleared, Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this).setTitle(R.string.about_app).setMessage("Finance Tracker v1.0").setPositiveButton("OK", null).show();
    }
}
