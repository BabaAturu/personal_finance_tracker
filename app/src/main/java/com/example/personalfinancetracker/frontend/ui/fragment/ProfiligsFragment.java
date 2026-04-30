package com.example.personalfinancetracker.frontend.ui.fragment;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Account;
import com.example.personalfinancetracker.backend.model.Debt;
import com.example.personalfinancetracker.backend.model.Goal;
import com.example.personalfinancetracker.backend.model.RecurringTransaction;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.model.User;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.example.personalfinancetracker.backend.utils.PreferenceManager;
import com.example.personalfinancetracker.frontend.ui.activity.LoginActivity;
import com.example.personalfinancetracker.frontend.ui.activity.RecurringTransactionsActivity;
import com.example.personalfinancetracker.frontend.ui.activity.SettingsActivity;
import com.example.personalfinancetracker.frontend.util.CurrencyManager;
import com.yalantis.ucrop.UCrop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class ProfiligsFragment extends Fragment {

    private TextView tvUserName, tvUserEmail;
    private TextView tvTotalTransactions, tvLinkedAccounts, tvActiveBudgets, tvTotalBalance;
    private ImageView ivUserProfile;
    private FinanceViewModel viewModel;
    private User currentUser;
    private List<Transaction> allTransactions;
    private List<Debt> allDebts;
    private List<Goal> allGoals;
    private List<RecurringTransaction> allRecurring;

    private final ActivityResultLauncher<Intent> exportLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    writeCsvToUri(result.getData().getData());
                }
            }
    );

    private final ActivityResultLauncher<String> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    startCrop(uri);
                }
            }
    );

    private final ActivityResultLauncher<Intent> cropActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    final Uri resultUri = UCrop.getOutput(result.getData());
                    if (resultUri != null && currentUser != null) {
                        String savedPath = saveImageToInternalStorage(resultUri);
                        if (savedPath != null) {
                            currentUser.setProfileImagePath(savedPath);
                            viewModel.setUserProfile(currentUser);
                            Toast.makeText(getContext(), "Profile photo updated", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profiilgs, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        initViews(view);
        setupInteractivity(view);
        observeData();
        return view;
    }

    private void initViews(View view) {
        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        ivUserProfile = view.findViewById(R.id.ivUserProfile);
        
        tvTotalTransactions = view.findViewById(R.id.tvTotalTransactionsValue);
        tvLinkedAccounts = view.findViewById(R.id.tvLinkedAccountsValue);
        tvActiveBudgets = view.findViewById(R.id.tvActiveBudgetsValue);
        tvTotalBalance = view.findViewById(R.id.tvTotalBalanceValue);
    }

    private void observeData() {
        viewModel.getUserProfile().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                currentUser = user;
                tvUserName.setText(user.getFullName());
                tvUserEmail.setText(user.getEmail());
                if (user.getProfileImagePath() != null && !user.getProfileImagePath().isEmpty()) {
                    Glide.with(this).load(user.getProfileImagePath()).placeholder(android.R.drawable.ic_menu_myplaces).into(ivUserProfile);
                }
            }
        });
        
        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                this.allTransactions = transactions;
                tvTotalTransactions.setText(String.valueOf(transactions.size()));
            }
        });

        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            if (accounts != null) {
                tvLinkedAccounts.setText(String.valueOf(accounts.size()));
                double totalBalance = 0;
                for (Account acc : accounts) {
                    totalBalance += CurrencyManager.convertToETB(requireContext(), acc.getBalance(), acc.getCurrency());
                }
                tvTotalBalance.setText(String.format(Locale.getDefault(), "%.2f", totalBalance));
            }
        });

        viewModel.getAllBudgets().observe(getViewLifecycleOwner(), budgets -> {
            if (budgets != null) tvActiveBudgets.setText(String.valueOf(budgets.size()));
        });

        viewModel.getAllDebts().observe(getViewLifecycleOwner(), debts -> this.allDebts = debts);
        viewModel.getAllGoals().observe(getViewLifecycleOwner(), goals -> this.allGoals = goals);
        viewModel.getAllRecurring().observe(getViewLifecycleOwner(), recurring -> this.allRecurring = recurring);
    }

    private void setupInteractivity(View view) {
        view.findViewById(R.id.btnManageCategories).setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new AllCategoriesFragment())
                    .addToBackStack(null)
                    .commit();
        });

        view.findViewById(R.id.btnRecurringTransactions).setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), RecurringTransactionsActivity.class));
        });
        
        view.findViewById(R.id.btnFinancialGoals).setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new FinancialGoalsFragment())
                    .addToBackStack(null)
                    .commit();
        });

        view.findViewById(R.id.btnDebtTracker).setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new DebtTrackerFragment())
                    .addToBackStack(null)
                    .commit();
        });
        
        view.findViewById(R.id.btnExportData).setOnClickListener(v -> startExportProcess());
        view.findViewById(R.id.btnEditPhoto).setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        view.findViewById(R.id.btnSettings).setOnClickListener(v -> startActivity(new Intent(getActivity(), SettingsActivity.class)));
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> logoutUser());
        
        tvUserName.setOnClickListener(v -> showUpdateProfileDialog());
        tvUserEmail.setOnClickListener(v -> showUpdateProfileDialog());
    }

    private void logoutUser() {
        new PreferenceManager(requireContext()).setLoggedIn(false);
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) getActivity().finish();
    }

    private void showUpdateProfileDialog() {
        if (currentUser == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Update Profile");
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        final EditText etName = new EditText(getContext());
        etName.setHint("Full Name");
        etName.setText(currentUser.getFullName());
        layout.addView(etName);
        final EditText etEmail = new EditText(getContext());
        etEmail.setHint("Email");
        etEmail.setText(currentUser.getEmail());
        layout.addView(etEmail);
        builder.setView(layout);
        builder.setPositiveButton("Save", (dialog, which) -> {
            currentUser.setFullName(etName.getText().toString().trim());
            currentUser.setEmail(etEmail.getText().toString().trim());
            viewModel.setUserProfile(currentUser);
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void startExportProcess() {
        if ((allTransactions == null || allTransactions.isEmpty()) && 
            (allDebts == null || allDebts.isEmpty()) &&
            (allGoals == null || allGoals.isEmpty())) {
            Toast.makeText(getContext(), "No data to export", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, "full_finance_report_" + System.currentTimeMillis() + ".csv");
        exportLauncher.launch(intent);
    }

    private void writeCsvToUri(Uri uri) {
        new Thread(() -> {
            boolean success = false;
            try {
                StringBuilder csv = new StringBuilder("TYPE,TITLE,CATEGORY/PERSON,AMOUNT,DATE,STATUS/REMARK\n");
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
                
                // 1. Transactions
                if (allTransactions != null) {
                    csv.append("\n--- TRANSACTIONS ---\n");
                    for (Transaction t : allTransactions) {
                        csv.append(t.isIncome() ? "INCOME" : "EXPENSE").append(",")
                           .append(escapeCsv(t.getTitle())).append(",")
                           .append(escapeCsv(t.getCategory())).append(",")
                           .append(t.getAmount()).append(",")
                           .append(dateFormat.format(new Date(t.getDate()))).append(",")
                           .append("Completed\n");
                    }
                }

                // 2. Debts
                if (allDebts != null) {
                    csv.append("\n--- DEBTS & LOANS ---\n");
                    for (Debt d : allDebts) {
                        csv.append(d.isLent() ? "LENT" : "BORROWED").append(",")
                           .append("Debt Record").append(",")
                           .append(escapeCsv(d.getPersonName())).append(",")
                           .append(d.getAmount()).append(",")
                           .append(dateFormat.format(new Date(d.getDueDate()))).append(",")
                           .append(d.isSettled() ? "Paid" : "Pending").append("\n");
                    }
                }

                // 3. Goals
                if (allGoals != null) {
                    csv.append("\n--- FINANCIAL GOALS ---\n");
                    for (Goal g : allGoals) {
                        csv.append("GOAL").append(",")
                           .append(escapeCsv(g.getTitle())).append(",")
                           .append("Saving").append(",")
                           .append(g.getSavedAmount()).append("/").append(g.getTargetAmount()).append(",")
                           .append(dateFormat.format(new Date(g.getDeadline()))).append(",")
                           .append(g.getSavedAmount() >= g.getTargetAmount() ? "Achieved" : "In Progress").append("\n");
                    }
                }

                // 4. Recurring
                if (allRecurring != null) {
                    csv.append("\n--- RECURRING PAYMENTS ---\n");
                    for (RecurringTransaction r : allRecurring) {
                        csv.append("RECURRING").append(",")
                           .append(escapeCsv(r.getTitle())).append(",")
                           .append(escapeCsv(r.getCategory())).append(",")
                           .append(r.getAmount()).append(",")
                           .append("Day: " + r.getDayOfMonth()).append(",")
                           .append(r.isIncome() ? "Incoming" : "Outgoing").append("\n");
                    }
                }
                
                try (OutputStream os = requireContext().getContentResolver().openOutputStream(uri)) {
                    if (os != null) {
                        os.write(csv.toString().getBytes());
                        os.flush();
                        success = true;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                final boolean finalSuccess = success;
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (finalSuccess) {
                        Toast.makeText(getContext(), "Full report exported successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Export failed", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }

    private String escapeCsv(String text) {
        if (text == null) return "";
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }

    private void startCrop(@NonNull Uri uri) {
        String destinationFileName = "CropImage_" + UUID.randomUUID().toString() + ".jpg";
        UCrop.Options options = new UCrop.Options();
        options.setCircleDimmedLayer(true);
        options.setToolbarColor(ContextCompat.getColor(requireContext(), R.color.background_dark));
        options.setToolbarWidgetColor(ContextCompat.getColor(requireContext(), R.color.white));
        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(requireContext().getCacheDir(), destinationFileName)))
                .withAspectRatio(1, 1).withMaxResultSize(1000, 1000).withOptions(options);
        cropActivityResultLauncher.launch(uCrop.getIntent(requireContext()));
    }

    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            File file = new File(requireContext().getFilesDir(), "profile_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) outputStream.write(buffer, 0, read);
            outputStream.close();
            inputStream.close();
            return file.getAbsolutePath();
        } catch (Exception e) { return null; }
    }
}
