package com.example.personalfinancetracker.frontend.ui.fragment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Account;
import com.example.personalfinancetracker.backend.model.Debt;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.google.android.material.textfield.TextInputLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DebtTrackerFragment extends Fragment {

    private FinanceViewModel viewModel;
    private RecyclerView rvDebts;
    private DebtAdapter adapter;
    private TextView tabLent, tabBorrowed;
    private boolean isLentMode = true;
    private long selectedDueDate = 0;
    private int selectedAccountId = -1;
    private List<Account> availableAccounts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_debt_tracker, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        
        initViews(view);
        setupTabs();
        observeData();
        
        return view;
    }

    private void initViews(View view) {
        rvDebts = view.findViewById(R.id.rvDebts);
        tabLent = view.findViewById(R.id.tabLent);
        tabBorrowed = view.findViewById(R.id.tabBorrowed);

        rvDebts.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DebtAdapter(new ArrayList<>());
        rvDebts.setAdapter(adapter);

        view.findViewById(R.id.btnBackDebt).setOnClickListener(v -> requireActivity().onBackPressed());
        view.findViewById(R.id.fabAddDebt).setOnClickListener(v -> showAddDebtDialog());
    }

    private void setupTabs() {
        tabLent.setOnClickListener(v -> {
            isLentMode = true;
            updateTabUI();
            observeData();
        });
        tabBorrowed.setOnClickListener(v -> {
            isLentMode = false;
            updateTabUI();
            observeData();
        });
    }

    private void updateTabUI() {
        tabLent.setBackgroundResource(isLentMode ? R.drawable.bg_tab_active : 0);
        tabLent.setTextColor(ContextCompat.getColor(requireContext(), isLentMode ? R.color.white : R.color.text_secondary));
        tabBorrowed.setBackgroundResource(!isLentMode ? R.drawable.bg_tab_active : 0);
        tabBorrowed.setTextColor(ContextCompat.getColor(requireContext(), !isLentMode ? R.color.white : R.color.text_secondary));
    }

    private void observeData() {
        viewModel.getAllDebts().observe(getViewLifecycleOwner(), debts -> {
            if (debts != null) {
                List<Debt> filtered = new ArrayList<>();
                for (Debt d : debts) {
                    if (d.isLent() == isLentMode) {
                        filtered.add(d);
                    }
                }
                adapter.updateList(filtered);
            }
        });

        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            if (accounts != null) {
                availableAccounts = accounts;
            }
        });
    }

    private void showAddDebtDialog() {
        showDebtDialog(null);
    }

    private void showEditDebtDialog(Debt debt) {
        showDebtDialog(debt);
    }

    private void showDebtDialog(@Nullable Debt debt) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View v = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_transaction, null);
        builder.setView(v);
        
        AlertDialog dialog = builder.create();

        TextView tvTitle = v.findViewById(R.id.tvDialogTitle);
        if (debt == null) {
            tvTitle.setText(isLentMode ? "Add Lent Money" : "Add Borrowed Money");
            selectedDueDate = 0;
            selectedAccountId = -1;
        } else {
            tvTitle.setText("Edit Debt");
            selectedDueDate = debt.getDueDate();
            selectedAccountId = debt.getAccountId();
        }
        
        TextInputLayout tilName = v.findViewById(R.id.tilTitle);
        tilName.setHint("Person Name");
        EditText etName = v.findViewById(R.id.etTitle);
        
        TextInputLayout tilAmount = v.findViewById(R.id.tilAmount);
        tilAmount.setHint("Amount");
        EditText etAmount = v.findViewById(R.id.etAmount);

        TextInputLayout tilDate = v.findViewById(R.id.tilCategory);
        tilDate.setHint("Due Date");
        EditText etDate = v.findViewById(R.id.etCategory);
        etDate.setFocusable(false);

        if (debt != null) {
            etName.setText(debt.getPersonName());
            etAmount.setText(String.valueOf(debt.getAmount()));
            if (debt.getDueDate() > 0) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                etDate.setText(sdf.format(new Date(debt.getDueDate())));
            }
        }

        etDate.setOnClickListener(view -> {
            Calendar c = Calendar.getInstance();
            if (selectedDueDate > 0) c.setTimeInMillis(selectedDueDate);
            new DatePickerDialog(requireContext(), (dp, year, month, day) -> {
                Calendar sel = Calendar.getInstance();
                sel.set(year, month, day);
                selectedDueDate = sel.getTimeInMillis();
                etDate.setText(day + "/" + (month + 1) + "/" + year);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        EditText etAccount = v.findViewById(R.id.etAccount);
        if (debt != null) {
            for (Account a : availableAccounts) {
                if (a.getId() == debt.getAccountId()) {
                    etAccount.setText(a.getName());
                    break;
                }
            }
        }

        etAccount.setOnClickListener(view -> {
            if (availableAccounts.isEmpty()) {
                Toast.makeText(getContext(), "Please add an account first", Toast.LENGTH_SHORT).show();
                return;
            }
            
            ArrayAdapter<Account> accountArrayAdapter = new ArrayAdapter<Account>(requireContext(), R.layout.item_account_type, availableAccounts) {
                @NonNull
                @Override
                public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                    if (convertView == null) {
                        convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_account_type, parent, false);
                    }
                    Account acc = getItem(position);
                    ImageView icon = convertView.findViewById(R.id.ivAccountTypeIcon);
                    TextView name = convertView.findViewById(R.id.tvAccountTypeName);
                    if (acc != null) {
                        icon.setImageResource(acc.getIconRes());
                        name.setText(acc.getName());
                    }
                    return convertView;
                }
            };

            new AlertDialog.Builder(requireContext())
                    .setTitle("Select Account")
                    .setAdapter(accountArrayAdapter, (d, which) -> {
                        Account selected = availableAccounts.get(which);
                        selectedAccountId = selected.getId();
                        etAccount.setText(selected.getName());
                    }).show();
        });

        v.findViewById(R.id.btnSave).setOnClickListener(view -> {
            String name = etName.getText().toString().trim();
            String amtStr = etAmount.getText().toString().trim();
            if (!name.isEmpty() && !amtStr.isEmpty() && selectedAccountId != -1) {
                try {
                    double amount = Double.parseDouble(amtStr);
                    if (debt == null) {
                        Debt newDebt = new Debt(selectedAccountId, name, amount, isLentMode, selectedDueDate, "", false);
                        viewModel.insertDebt(newDebt);
                        Toast.makeText(getContext(), "Debt Saved!", Toast.LENGTH_SHORT).show();
                    } else {
                        debt.setPersonName(name);
                        debt.setAmount(amount);
                        debt.setAccountId(selectedAccountId);
                        debt.setDueDate(selectedDueDate);
                        viewModel.updateDebt(debt);
                        Toast.makeText(getContext(), "Debt Updated!", Toast.LENGTH_SHORT).show();
                    }
                    dialog.dismiss();
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Please fill all fields and select account", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private class DebtAdapter extends RecyclerView.Adapter<DebtAdapter.VH> {
        private List<Debt> list;
        DebtAdapter(List<Debt> list) { this.list = list; }
        
        void updateList(List<Debt> newList) {
            this.list = newList;
            notifyDataSetChanged();
        }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_transaction, p, false));
        }

        @Override public void onBindViewHolder(@NonNull VH h, int p) {
            Debt debt = list.get(p);
            h.name.setText(debt.getPersonName());
            h.amount.setText(String.format(Locale.getDefault(), "%.2f ETB", debt.getAmount()));
            
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            h.date.setText("Due: " + (debt.getDueDate() > 0 ? sdf.format(new Date(debt.getDueDate())) : "No date"));
            
            h.icon.setImageResource(android.R.drawable.ic_menu_recent_history);
            h.amount.setTextColor(ContextCompat.getColor(requireContext(), debt.isLent() ? R.color.primary_teal : R.color.cat_food));
            
            h.itemView.setOnLongClickListener(v -> {
                String[] options = {"Edit", "Delete"};
                new AlertDialog.Builder(requireContext())
                        .setTitle("Options")
                        .setItems(options, (dialog, which) -> {
                            if (which == 0) {
                                showEditDebtDialog(debt);
                            } else {
                                new AlertDialog.Builder(requireContext())
                                        .setTitle("Delete Debt")
                                        .setMessage("Are you sure?")
                                        .setPositiveButton("Delete", (d, w) -> viewModel.deleteDebt(debt))
                                        .setNegativeButton("Cancel", null).show();
                            }
                        }).show();
                return true;
            });
        }

        @Override public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView name, amount, date;
            ImageView icon;
            VH(View v) { super(v);
                name = v.findViewById(R.id.tvTransactionTitle);
                amount = v.findViewById(R.id.tvTransactionAmount);
                date = v.findViewById(R.id.tvTransactionDate);
                icon = v.findViewById(R.id.ivTransactionIcon);
            }
        }
    }
}
