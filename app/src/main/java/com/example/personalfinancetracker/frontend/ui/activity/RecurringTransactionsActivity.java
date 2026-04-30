package com.example.personalfinancetracker.frontend.ui.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Account;
import com.example.personalfinancetracker.backend.model.Category;
import com.example.personalfinancetracker.backend.model.RecurringTransaction;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.example.personalfinancetracker.frontend.util.CurrencyManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputLayout;
import java.util.ArrayList;
import java.util.List;

public class RecurringTransactionsActivity extends BaseActivity {

    private FinanceViewModel viewModel;
    private RecyclerView rvRecurring;
    private RecurringAdapter adapter;
    private View emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recurring_transactions);

        viewModel = new ViewModelProvider(this).get(FinanceViewModel.class);
        rvRecurring = findViewById(R.id.rvRecurring);
        emptyState = findViewById(R.id.tvEmptyRecurring);

        rvRecurring.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecurringAdapter(new ArrayList<>(), rt -> showDeleteConfirmation(rt));
        rvRecurring.setAdapter(adapter);

        findViewById(R.id.fabAddRecurring).setOnClickListener(v -> showAddRecurringDialog());

        viewModel.getAllRecurring().observe(this, recurringTransactions -> {
            if (recurringTransactions == null || recurringTransactions.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                rvRecurring.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.GONE);
                rvRecurring.setVisibility(View.VISIBLE);
                adapter.updateList(recurringTransactions);
            }
        });
    }

    private void showDeleteConfirmation(RecurringTransaction rt) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Recurring")
                .setMessage("Are you sure you want to stop this recurring transaction?")
                .setPositiveButton(R.string.delete, (dialog, which) -> viewModel.deleteRecurring(rt))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showAddRecurringDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.FullScreenBottomSheetDialog);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_transaction, null);
        dialog.setContentView(view);

        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        tvTitle.setText(R.string.add_recurring);

        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etAmount = view.findViewById(R.id.etAmount);
        EditText etCategory = view.findViewById(R.id.etCategory);
        EditText etFrequency = view.findViewById(R.id.etFrequency);
        EditText etDay = view.findViewById(R.id.etDate);
        EditText etAccount = view.findViewById(R.id.etAccount);

        TextInputLayout tilFrequency = view.findViewById(R.id.tilFrequency);
        TextInputLayout tilDay = view.findViewById(R.id.tilDate);
        TextInputLayout tilAccount = view.findViewById(R.id.tilAccount);
        
        // Income/Expense Toggle Logic
        final boolean[] isIncome = {false};
        
        // frequency settings
        if (tilFrequency != null) {
            tilFrequency.setVisibility(View.VISIBLE);
            etFrequency.setText("Daily");
        }
        if (tilDay != null) {
            tilDay.setVisibility(View.VISIBLE);
            tilDay.setHint("Occurrence (e.g. Day 1)");
            etDay.setText("1");
        }

        etFrequency.setFocusable(false);
        etFrequency.setOnClickListener(v -> {
            String[] options = {"Daily", "Weekly", "Monthly"};
            new AlertDialog.Builder(this)
                    .setTitle("Select Frequency")
                    .setItems(options, (d, which) -> {
                        etFrequency.setText(options[which]);
                        if (options[which].equals("Daily")) {
                            tilDay.setVisibility(View.GONE);
                        } else {
                            tilDay.setVisibility(View.VISIBLE);
                            tilDay.setHint(options[which].equals("Weekly") ? "Day of Week (1-7)" : "Day of Month (1-28)");
                        }
                    }).show();
        });

        final int[] selectedAccountId = {-1};
        etAccount.setFocusable(false);
        etAccount.setOnClickListener(v -> {
            viewModel.getAllAccounts().observe(this, accounts -> {
                if (accounts == null || accounts.isEmpty()) return;
                String[] names = new String[accounts.size()];
                for (int i = 0; i < accounts.size(); i++) names[i] = accounts.get(i).getName();
                new AlertDialog.Builder(this).setItems(names, (d, which) -> {
                    etAccount.setText(names[which]);
                    selectedAccountId[0] = accounts.get(which).getId();
                }).show();
            });
        });

        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String amountStr = etAmount.getText().toString();
            String freq = etFrequency.getText().toString();
            String dayStr = etDay.getText().toString();
            
            if (!title.isEmpty() && !amountStr.isEmpty() && selectedAccountId[0] != -1) {
                double amount = Double.parseDouble(amountStr);
                int day = dayStr.isEmpty() ? 1 : Integer.parseInt(dayStr);
                
                // Title based income detection as fallback
                boolean autoIncome = title.toLowerCase().contains("salary") || title.toLowerCase().contains("income");
                
                RecurringTransaction rt = new RecurringTransaction(title, amount, etCategory.getText().toString(), 
                        autoIncome, freq, day, selectedAccountId[0]);
                
                viewModel.insertRecurring(rt);
                dialog.dismiss();
                Toast.makeText(this, "Recurring Transaction Set", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private class RecurringAdapter extends RecyclerView.Adapter<RecurringAdapter.VH> {
        private List<RecurringTransaction> list;
        private final OnItemLongClickListener listener;

        RecurringAdapter(List<RecurringTransaction> list, OnItemLongClickListener listener) {
            this.list = list;
            this.listener = listener;
        }

        void updateList(List<RecurringTransaction> newList) { this.list = newList; notifyDataSetChanged(); }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recurring_transaction, parent, false));
        }

        @Override public void onBindViewHolder(@NonNull VH holder, int position) {
            RecurringTransaction rt = list.get(position);
            holder.title.setText(rt.getTitle());
            holder.amount.setText(CurrencyManager.formatAmount(holder.itemView.getContext(), rt.getAmount()));
            holder.details.setText(rt.getFrequency() + " - " + rt.getCategory());
            
            holder.itemView.setOnLongClickListener(v -> {
                listener.onLongClick(rt);
                return true;
            });
        }

        @Override public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView title, details, amount;
            VH(View v) {
                super(v);
                title = v.findViewById(R.id.tvRecurringTitle);
                details = v.findViewById(R.id.tvRecurringDetails);
                amount = v.findViewById(R.id.tvRecurringAmount);
            }
        }
    }

    interface OnItemLongClickListener { void onLongClick(RecurringTransaction rt); }
}
