package com.example.personalfinancetracker.frontend.ui.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Account;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.model.Budget;
import com.example.personalfinancetracker.backend.model.Category;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.example.personalfinancetracker.frontend.ui.fragment.AlertsFragment;
import com.example.personalfinancetracker.frontend.ui.fragment.BalanceFragment;
import com.example.personalfinancetracker.frontend.ui.fragment.FinancialGoalsFragment;
import com.example.personalfinancetracker.frontend.ui.fragment.DebtTrackerFragment;
import com.example.personalfinancetracker.frontend.ui.fragment.HomeFragment;
import com.example.personalfinancetracker.frontend.ui.fragment.ProfiligsFragment;
import com.example.personalfinancetracker.frontend.ui.fragment.ReportsFragment;
import com.example.personalfinancetracker.backend.utils.PreferenceManager;
import com.example.personalfinancetracker.frontend.util.BiometricHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends BaseActivity {

    private View[] navItems;
    private ImageView[] navIcons;
    private TextView[] navTexts;
    private View mainContent;
    private FinanceViewModel financeViewModel;
    private int selectedAccountId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        financeViewModel = new ViewModelProvider(this).get(FinanceViewModel.class);
        mainContent = findViewById(R.id.fragment_container);
        mainContent.setVisibility(View.GONE); 

        checkSecurityAndInitialize();
    }

    private void checkSecurityAndInitialize() {
        PreferenceManager prefManager = new PreferenceManager(this);
        if (prefManager.isSecurityEnabled() && BiometricHelper.isBiometricAvailable(this)) {
            BiometricHelper.showBiometricPrompt(this, new BiometricHelper.BiometricCallback() {
                @Override
                public void onAuthenticationSuccess() {
                    runOnUiThread(() -> {
                        mainContent.setVisibility(View.VISIBLE);
                        initializeApp();
                    });
                }

                @Override
                public void onAuthenticationError(String error) {
                    Toast.makeText(MainActivity.this, "Authentication failed. Click to retry.", Toast.LENGTH_LONG).show();
                    findViewById(android.R.id.content).setOnClickListener(v -> checkSecurityAndInitialize());
                }
            });
        } else {
            mainContent.setVisibility(View.VISIBLE);
            initializeApp();
        }
    }

    private void initializeApp() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0); 
            return insets;
        });

        initViews();
        setupNavigation();
        setupTopBar();
        setupFAB();
        
        if (getSupportFragmentManager().findFragmentById(R.id.fragment_container) == null) {
            selectNavigationItem(0); 
        }
    }

    private void initViews() {
        navItems = new View[]{
                findViewById(R.id.navHome),
                findViewById(R.id.navReports),
                findViewById(R.id.navTransactions),
                findViewById(R.id.navProfile)
        };

        navIcons = new ImageView[]{
                findViewById(R.id.icHome),
                findViewById(R.id.icReports),
                findViewById(R.id.icTransactions),
                findViewById(R.id.icProfile)
        };

        navTexts = new TextView[]{
                findViewById(R.id.tvHome),
                findViewById(R.id.tvReports),
                findViewById(R.id.tvTransactions),
                findViewById(R.id.tvProfile)
        };
    }

    private void setupNavigation() {
        for (int i = 0; i < navItems.length; i++) {
            final int index = i;
            navItems[i].setOnClickListener(v -> selectNavigationItem(index));
        }
    }

    private void setupTopBar() {
        findViewById(R.id.btnSearch).setOnClickListener(v -> {
            startActivity(new Intent(this, SearchActivity.class));
        });
            
        findViewById(R.id.btnNotifications).setOnClickListener(v -> {
            deselectAllNavItems();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new AlertsFragment())
                    .addToBackStack(null)
                    .commit();
        });

        findViewById(R.id.btnSettingsTop).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    private void deselectAllNavItems() {
        for (int i = 0; i < navItems.length; i++) {
            int color = R.color.text_secondary_color;
            navIcons[i].setColorFilter(ContextCompat.getColor(this, color));
            navTexts[i].setTextColor(ContextCompat.getColor(this, color));
        }
    }

    private void setupFAB() {
        findViewById(R.id.fabMain).setOnClickListener(v -> {
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentFragment instanceof BalanceFragment) {
                ((BalanceFragment) currentFragment).showAddAccountDialog();
            } else {
                showAddOptionsSheet();
            }
        });
    }

    private void showAddOptionsSheet() {
        BottomSheetDialog optionsSheet = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.layout_add_options, null);
        
        view.findViewById(R.id.btnIncome).setOnClickListener(v -> {
            optionsSheet.dismiss();
            showTransactionDialog(true);
        });

        view.findViewById(R.id.btnExpense).setOnClickListener(v -> {
            optionsSheet.dismiss();
            showTransactionDialog(false);
        });

        view.findViewById(R.id.btnGoalOption).setOnClickListener(v -> {
            optionsSheet.dismiss();
            deselectAllNavItems();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new FinancialGoalsFragment())
                    .addToBackStack(null)
                    .commit();
        });

        view.findViewById(R.id.btnDebtOption).setOnClickListener(v -> {
            optionsSheet.dismiss();
            deselectAllNavItems();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new DebtTrackerFragment())
                    .addToBackStack(null)
                    .commit();
        });

        view.findViewById(R.id.btnRecurringOption).setOnClickListener(v -> {
            optionsSheet.dismiss();
            startActivity(new Intent(this, RecurringTransactionsActivity.class));
        });

        view.findViewById(R.id.btnSetBudget).setOnClickListener(v -> {
            optionsSheet.dismiss();
            showSetLimitDialog();
        });

        optionsSheet.setContentView(view);
        optionsSheet.show();
    }

    private void showSetLimitDialog() {
        BottomSheetDialog limitDialog = new BottomSheetDialog(this, R.style.FullScreenBottomSheetDialog);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_transaction, null);
        
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        tvTitle.setText(R.string.set_spending_limit);
        
        TextInputLayout tilTitle = view.findViewById(R.id.tilTitle);
        tilTitle.setHint(getString(R.string.budget_title_hint));
        
        TextInputLayout tilAmount = view.findViewById(R.id.tilAmount);
        tilAmount.setHint(getString(R.string.limit_amount_hint));

        TextInputEditText etTitle = view.findViewById(R.id.etTitle);
        TextInputEditText etAmount = view.findViewById(R.id.etAmount);
        TextInputEditText etCategory = view.findViewById(R.id.etCategory);
        
        view.findViewById(R.id.tilDate).setVisibility(View.GONE);
        view.findViewById(R.id.tvSelectAccount).setVisibility(View.GONE);
        view.findViewById(R.id.tilAccount).setVisibility(View.GONE);

        etCategory.setOnClickListener(v -> showCategoryPicker(etCategory, false));

        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String amountStr = etAmount.getText().toString();
            String category = etCategory.getText().toString();

            if (!title.isEmpty() && !amountStr.isEmpty()) {
                try {
                    double amount = Double.parseDouble(amountStr);
                    Budget budget = new Budget(category, amount, 0.0);
                    financeViewModel.insertBudget(budget);
                    Toast.makeText(this, R.string.saved_successfully, Toast.LENGTH_SHORT).show();
                    limitDialog.dismiss();
                } catch (Exception e) {
                    Toast.makeText(this, R.string.error_saving, Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            }
        });

        limitDialog.setContentView(view);
        limitDialog.show();
    }

    private void showTransactionDialog(boolean isIncome) {
        BottomSheetDialog addDialog = new BottomSheetDialog(this, R.style.FullScreenBottomSheetDialog);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_transaction, null);
        
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        tvTitle.setText(isIncome ? R.string.add_income : R.string.add_expense);
        
        TextInputEditText etTitle = view.findViewById(R.id.etTitle);
        TextInputEditText etAmount = view.findViewById(R.id.etAmount);
        TextInputEditText etCategory = view.findViewById(R.id.etCategory);
        TextInputEditText etAccount = view.findViewById(R.id.etAccount);
        TextInputEditText etDate = view.findViewById(R.id.etDate);
        
        Calendar selectedDate = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        etDate.setText(dateFormat.format(selectedDate.getTime()));

        etDate.setOnClickListener(v -> {
            DatePickerDialog picker = new DatePickerDialog(this, (view1, year, month, dayOfMonth) -> {
                selectedDate.set(Calendar.YEAR, year);
                selectedDate.set(Calendar.MONTH, month);
                selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                etDate.setText(dateFormat.format(selectedDate.getTime()));
            }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH), selectedDate.get(Calendar.DAY_OF_MONTH));
            picker.show();
        });

        selectedAccountId = -1;
        etCategory.setFocusable(false);
        etCategory.setOnClickListener(v -> showCategoryPicker(etCategory, isIncome));
        
        etAccount.setFocusable(false);
        etAccount.setOnClickListener(v -> {
            financeViewModel.getAllAccounts().observe(this, accounts -> {
                if (accounts == null || accounts.isEmpty()) {
                    Toast.makeText(this, R.string.no_saved_accounts, Toast.LENGTH_SHORT).show();
                    return;
                }
                String[] accountNames = new String[accounts.size()];
                for (int i = 0; i < accounts.size(); i++) {
                    accountNames[i] = accounts.get(i).getName();
                }
                
                new AlertDialog.Builder(this)
                        .setTitle(R.string.select_account)
                        .setItems(accountNames, (dialog, which) -> {
                            Account selected = accounts.get(which);
                            selectedAccountId = selected.getId();
                            etAccount.setText(selected.getName());
                        }).show();
            });
        });

        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String amountStr = etAmount.getText().toString();
            String category = etCategory.getText().toString();
            
            if (!title.isEmpty() && !amountStr.isEmpty() && selectedAccountId != -1) {
                try {
                    double amount = Double.parseDouble(amountStr);
                    Transaction transaction = new Transaction(1, selectedAccountId, title, selectedDate.getTimeInMillis(), amount, category, isIncome);
                    financeViewModel.insertTransaction(transaction);
                    Toast.makeText(this, R.string.saved_successfully, Toast.LENGTH_SHORT).show();
                    addDialog.dismiss();
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            }
        });

        addDialog.setContentView(view);
        addDialog.show();
    }

    private void showCategoryPicker(TextInputEditText target, boolean isIncomeInitial) {
        BottomSheetDialog sheet = new BottomSheetDialog(this, R.style.FullScreenBottomSheetDialog);
        View content = LayoutInflater.from(this).inflate(R.layout.sheet_category_picker, null);
        
        RecyclerView rv = content.findViewById(R.id.rvCategoryPicker);
        rv.setLayoutManager(new LinearLayoutManager(this));
        
        final boolean[] isIncome = {isIncomeInitial};
        final String[] selectedCategory = {target.getText().toString()};

        TextView tabExpenses = content.findViewById(R.id.tabExpenses);
        TextView tabIncome = content.findViewById(R.id.tabIncome);
        View btnEdit = content.findViewById(R.id.btnEditMode);
        View fabAdd = content.findViewById(R.id.fabAddCategory);
        
        fabAdd.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("New Category");
            final EditText input = new EditText(this);
            input.setHint("Category Name");
            builder.setView(input);
            builder.setPositiveButton(R.string.add, (dialog, which) -> {
                String name = input.getText().toString().trim();
                if (!name.isEmpty()) {
                    financeViewModel.insertCategory(new Category(name, android.R.drawable.ic_menu_gallery, isIncome[0], "#4CAF50"));
                    updateCategoryList(rv, isIncome[0], selectedCategory[0], n -> selectedCategory[0] = n);
                }
            });
            builder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.cancel());
            builder.show();
        });

        btnEdit.setOnClickListener(v -> {
            Toast.makeText(this, "Edit mode enabled", Toast.LENGTH_SHORT).show();
        });
        
        View.OnClickListener updateTabs = v -> {
            isIncome[0] = (v == tabIncome);
            tabIncome.setBackgroundResource(isIncome[0] ? R.drawable.bg_tab_active : 0);
            tabIncome.setTextColor(ContextCompat.getColor(this, isIncome[0] ? R.color.white : R.color.text_secondary));
            tabExpenses.setBackgroundResource(!isIncome[0] ? R.drawable.bg_tab_active : 0);
            tabExpenses.setTextColor(ContextCompat.getColor(this, !isIncome[0] ? R.color.white : R.color.text_secondary));
            
            updateCategoryList(rv, isIncome[0], selectedCategory[0], name -> selectedCategory[0] = name);
        };

        tabExpenses.setOnClickListener(updateTabs);
        tabIncome.setOnClickListener(updateTabs);
        
        if (isIncome[0]) {
            tabIncome.setBackgroundResource(R.drawable.bg_tab_active);
            tabIncome.setTextColor(ContextCompat.getColor(this, R.color.white));
            updateCategoryList(rv, true, selectedCategory[0], name -> selectedCategory[0] = name);
        } else {
            tabExpenses.setBackgroundResource(R.drawable.bg_tab_active);
            tabExpenses.setTextColor(ContextCompat.getColor(this, R.color.white));
            updateCategoryList(rv, false, selectedCategory[0], name -> selectedCategory[0] = name);
        }

        content.findViewById(R.id.btnBackPicker).setOnClickListener(v -> sheet.dismiss());
        content.findViewById(R.id.btnOk).setOnClickListener(v -> {
            target.setText(selectedCategory[0]);
            sheet.dismiss();
        });

        sheet.setContentView(content);
        sheet.show();
    }

    private void updateCategoryList(RecyclerView rv, boolean isIncome, String selected, CategoryListCallback callback) {
        financeViewModel.getCategoriesByType(isIncome).observe(this, categories -> {
            if (categories != null && !categories.isEmpty()) {
                String[] names = new String[categories.size()];
                int[] icons = new int[categories.size()];
                for (int i = 0; i < categories.size(); i++) {
                    names[i] = categories.get(i).getName();
                    icons[i] = categories.get(i).getIconRes();
                }
                rv.setAdapter(new CategoryListAdapter(names, icons, selected, callback));
            } else {
                // Return all original categories as fallback
                String[] names;
                int[] icons;
                if (isIncome) {
                    names = new String[]{"Salary", "Investment", "Rewards", "Gifts", "Business", "Other"};
                    icons = new int[]{android.R.drawable.ic_menu_gallery, android.R.drawable.ic_menu_send, android.R.drawable.ic_menu_preferences, android.R.drawable.ic_menu_compass, android.R.drawable.ic_menu_sort_by_size, android.R.drawable.ic_menu_directions};
                } else {
                    names = new String[]{"Food", "Shopping", "Utilities", "Gas", "Groceries", "Transport", "Healthcare", "Education", "Personal Care", "Housing", "Entertainment", "Others"};
                    icons = new int[]{android.R.drawable.ic_menu_gallery, android.R.drawable.ic_menu_send, android.R.drawable.ic_menu_preferences, android.R.drawable.ic_menu_compass, android.R.drawable.ic_menu_sort_by_size, android.R.drawable.ic_menu_directions, android.R.drawable.ic_menu_info_details, android.R.drawable.ic_menu_agenda, android.R.drawable.ic_menu_manage, android.R.drawable.ic_menu_myplaces, android.R.drawable.ic_menu_week, android.R.drawable.ic_menu_help};
                }
                rv.setAdapter(new CategoryListAdapter(names, icons, selected, callback));
            }
        });
    }

    interface CategoryListCallback { void onSelected(String name); }

    private static class CategoryListAdapter extends RecyclerView.Adapter<CategoryListAdapter.VH> {
        private final String[] names;
        private final int[] icons;
        private String selected;
        private final CategoryListCallback callback;

        CategoryListAdapter(String[] names, int[] icons, String selected, CategoryListCallback callback) {
            this.names = names;
            this.icons = icons;
            this.selected = selected;
            this.callback = callback;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_list, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            holder.icon.setImageResource(icons[Math.min(position, icons.length - 1)]);
            holder.title.setText(names[position]);
            holder.rb.setVisibility(View.VISIBLE);
            holder.rb.setChecked(names[position].equalsIgnoreCase(selected));
            
            holder.itemView.setOnClickListener(v -> {
                selected = names[position];
                callback.onSelected(selected);
                notifyDataSetChanged();
            });
            holder.rb.setOnClickListener(v -> holder.itemView.performClick());
        }

        @Override public int getItemCount() { return names.length; }

        static class VH extends RecyclerView.ViewHolder {
            ImageView icon;
            TextView title;
            RadioButton rb;
            VH(View itemView) {
                super(itemView);
                icon = itemView.findViewById(R.id.ivCategoryIcon);
                title = itemView.findViewById(R.id.tvCategoryName);
                rb = itemView.findViewById(R.id.rbSelect);
            }
        }
    }

    public void selectNavigationItem(int index) {
        for (int i = 0; i < navItems.length; i++) {
            int color = (i == index) ? R.color.text_primary_color : R.color.text_secondary_color;
            navIcons[i].setColorFilter(ContextCompat.getColor(this, color));
            navTexts[i].setTextColor(ContextCompat.getColor(this, color));
        }

        Fragment fragment = null;
        switch (index) {
            case 0: fragment = new HomeFragment(); break;
            case 1: fragment = new ReportsFragment(); break;
            case 2: fragment = new BalanceFragment(); break;
            case 3: fragment = new ProfiligsFragment(); break;
        }

        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        }
    }
}
