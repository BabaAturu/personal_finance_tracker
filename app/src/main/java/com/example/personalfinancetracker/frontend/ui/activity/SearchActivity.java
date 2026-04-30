package com.example.personalfinancetracker.frontend.ui.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Category;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.example.personalfinancetracker.frontend.adapter.TransactionAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SearchActivity extends BaseActivity {

    private FinanceViewModel viewModel;
    private EditText etSearch;
    private ChipGroup cgCategories;
    private TextView tvStart, tvEnd;
    private RecyclerView rvResults;
    private TransactionAdapter adapter;
    
    private List<Transaction> allTransactions = new ArrayList<>();
    private List<com.example.personalfinancetracker.frontend.model.Transaction> displayList = new ArrayList<>();
    
    private String selectedCategory = "All";
    private long startDate = 0, endDate = Long.MAX_VALUE;
    private String currentQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        viewModel = new ViewModelProvider(this).get(FinanceViewModel.class);
        initViews();
        setupListeners();
        observeData();
    }

    private void initViews() {
        etSearch = findViewById(R.id.etSearchQuery);
        cgCategories = findViewById(R.id.cgCategories);
        tvStart = findViewById(R.id.tvStartDate);
        tvEnd = findViewById(R.id.tvEndDate);
        rvResults = findViewById(R.id.rvSearchResults);

        rvResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(new ArrayList<>());
        rvResults.setAdapter(adapter);

        findViewById(R.id.btnBackSearch).setOnClickListener(v -> finish());
    }

    private void setupListeners() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString().toLowerCase().trim();
                performFilter();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        tvStart.setOnClickListener(v -> showDatePicker(true));
        tvEnd.setOnClickListener(v -> showDatePicker(false));
    }

    private void showDatePicker(boolean isStart) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day, isStart ? 0 : 23, isStart ? 0 : 59);
            if (isStart) {
                startDate = selected.getTimeInMillis();
                tvStart.setText(day + "/" + (month + 1));
            } else {
                endDate = selected.getTimeInMillis();
                tvEnd.setText(day + "/" + (month + 1));
            }
            performFilter();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void observeData() {
        viewModel.getAllCategories().observe(this, (List<Category> categories) -> {
            cgCategories.removeAllViews();
            addCategoryChip("All");
            if (categories != null) {
                for (Category cat : categories) {
                    addCategoryChip(cat.getName());
                }
            }
        });

        viewModel.getAllTransactions().observe(this, (List<Transaction> transactions) -> {
            if (transactions != null) {
                allTransactions = transactions;
                performFilter();
            }
        });
    }

    private void addCategoryChip(String categoryName) {
        Chip chip = new Chip(this);
        chip.setText(categoryName);
        chip.setCheckable(true);
        chip.setClickable(true);
        if (categoryName.equals("All")) chip.setChecked(true);
        
        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedCategory = categoryName;
                performFilter();
            }
        });
        cgCategories.addView(chip);
    }

    private void performFilter() {
        List<com.example.personalfinancetracker.frontend.model.Transaction> filtered = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());

        for (Transaction t : allTransactions) {
            boolean matchesQuery = t.getTitle().toLowerCase().contains(currentQuery);
            boolean matchesCategory = selectedCategory.equals("All") || t.getCategory().equalsIgnoreCase(selectedCategory);
            boolean matchesDate = t.getDate() >= startDate && t.getDate() <= endDate;

            if (matchesQuery && matchesCategory && matchesDate) {
                String amountPrefix = t.isIncome() ? "+$" : "-$";
                filtered.add(new com.example.personalfinancetracker.frontend.model.Transaction(
                        t.getId(),
                        t.getTitle(),
                        dateFormat.format(new Date(t.getDate())),
                        amountPrefix + String.format(Locale.getDefault(), "%.2f", t.getAmount()),
                        t.getCategory(),
                        t.isIncome()
                ));
            }
        }
        adapter.updateData(filtered);
    }
}
