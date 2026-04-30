package com.example.personalfinancetracker.frontend.ui.fragment;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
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
import com.example.personalfinancetracker.backend.model.Goal;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.google.android.material.textfield.TextInputLayout;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FinancialGoalsFragment extends Fragment {

    private FinanceViewModel viewModel;
    private RecyclerView rvGoals;
    private GoalAdapter adapter;
    private long selectedDeadline = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_financial_goals, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        
        initViews(view);
        observeData();
        
        return view;
    }

    private void initViews(View view) {
        rvGoals = view.findViewById(R.id.rvGoals);
        rvGoals.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new GoalAdapter(new ArrayList<>());
        rvGoals.setAdapter(adapter);

        view.findViewById(R.id.btnBackGoals).setOnClickListener(v -> requireActivity().onBackPressed());
        view.findViewById(R.id.fabAddGoal).setOnClickListener(v -> showGoalDialog(null));
    }

    private void observeData() {
        viewModel.getAllGoals().observe(getViewLifecycleOwner(), goals -> {
            if (goals != null) adapter.updateList(goals);
        });
    }

    private void showGoalDialog(@Nullable Goal goal) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_transaction, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        tvTitle.setText(goal == null ? "Add New Goal" : "Edit Goal");
        
        TextInputLayout tilTitle = dialogView.findViewById(R.id.tilTitle);
        tilTitle.setHint("Goal Name (e.g. New Car)");
        
        TextInputLayout tilAmount = dialogView.findViewById(R.id.tilAmount);
        tilAmount.setHint("Target Amount");

        TextInputLayout tilDeadline = dialogView.findViewById(R.id.tilCategory);
        tilDeadline.setHint("Select Deadline");

        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etAmount = dialogView.findViewById(R.id.etAmount);
        EditText etDeadline = dialogView.findViewById(R.id.etCategory);

        if (goal != null) {
            etTitle.setText(goal.getTitle());
            etAmount.setText(String.valueOf(goal.getTargetAmount()));
            selectedDeadline = goal.getDeadline();
            if (selectedDeadline > 0) {
                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(selectedDeadline);
                etDeadline.setText(c.get(Calendar.DAY_OF_MONTH) + "/" + (c.get(Calendar.MONTH) + 1) + "/" + c.get(Calendar.YEAR));
            }
        } else {
            selectedDeadline = 0;
        }

        dialogView.findViewById(R.id.tvSelectAccount).setVisibility(View.GONE);
        dialogView.findViewById(R.id.tilAccount).setVisibility(View.GONE);

        etDeadline.setFocusable(false);
        etDeadline.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            if (selectedDeadline > 0) c.setTimeInMillis(selectedDeadline);
            new DatePickerDialog(requireContext(), (view, year, month, day) -> {
                Calendar selected = Calendar.getInstance();
                selected.set(year, month, day);
                selectedDeadline = selected.getTimeInMillis();
                etDeadline.setText(day + "/" + (month + 1) + "/" + year);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        builder.setPositiveButton("Save", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            
            if (!title.isEmpty() && !amountStr.isEmpty()) {
                try {
                    double amount = Double.parseDouble(amountStr);
                    if (goal == null) {
                        Goal newGoal = new Goal(title, amount, 0, selectedDeadline, "#00BCD4");
                        viewModel.insertGoal(newGoal);
                        Toast.makeText(getContext(), "Goal Saved!", Toast.LENGTH_SHORT).show();
                    } else {
                        goal.setTitle(title);
                        goal.setTargetAmount(amount);
                        goal.setDeadline(selectedDeadline);
                        viewModel.updateGoal(goal);
                        Toast.makeText(getContext(), "Goal Updated!", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showUpdateGoalDialog(Goal goal) {
        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            if (accounts == null || accounts.isEmpty()) {
                Toast.makeText(getContext(), "እባክዎ መጀመሪያ አካውንት ይፍጠሩ!", Toast.LENGTH_LONG).show();
                return;
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_transaction, null);
            builder.setView(dialogView);

            TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
            tvTitle.setText("ለ" + goal.getTitle() + " ቁጠባ ይጨምሩ");
            
            EditText etAmount = dialogView.findViewById(R.id.etAmount);
            EditText etAccount = dialogView.findViewById(R.id.etAccount);
            
            dialogView.findViewById(R.id.tilTitle).setVisibility(View.GONE);
            dialogView.findViewById(R.id.tilCategory).setVisibility(View.GONE);
            dialogView.findViewById(R.id.tilDate).setVisibility(View.GONE);

            final int[] selectedAccountId = {-1};
            etAccount.setFocusable(false);
            etAccount.setOnClickListener(v -> {
                String[] accountNames = new String[accounts.size()];
                for (int i = 0; i < accounts.size(); i++) {
                    accountNames[i] = accounts.get(i).getName() + " (Bal: " + accounts.get(i).getBalance() + ")";
                }
                new AlertDialog.Builder(requireContext())
                        .setTitle("አካውንት ይምረጡ")
                        .setItems(accountNames, (d, which) -> {
                            selectedAccountId[0] = accounts.get(which).getId();
                            etAccount.setText(accounts.get(which).getName());
                        }).show();
            });

            builder.setPositiveButton("ቁጠብ", null);
            builder.setNegativeButton("ይቅር", null);
            
            AlertDialog dialog = builder.create();
            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String val = etAmount.getText().toString();
                if (!val.isEmpty() && selectedAccountId[0] != -1) {
                    double addedAmount = Double.parseDouble(val);
                    Account selectedAcc = null;
                    for(Account a : accounts) { if(a.getId() == selectedAccountId[0]) selectedAcc = a; }

                    if (selectedAcc != null && selectedAcc.getBalance() >= addedAmount) {
                        double oldAmount = goal.getSavedAmount();
                        goal.setSavedAmount(oldAmount + addedAmount);
                        viewModel.updateGoal(goal);

                        Transaction t = new Transaction(0, selectedAcc.getId(), 
                                "Goal Saving: " + goal.getTitle(), 
                                System.currentTimeMillis(), addedAmount, "Savings", false);
                        viewModel.insertTransaction(t);

                        Toast.makeText(getContext(), addedAmount + " ብር ተቆጥቧል!", Toast.LENGTH_SHORT).show();
                        if (goal.getSavedAmount() >= goal.getTargetAmount() && oldAmount < goal.getTargetAmount()) {
                            showCelebrationDialog(goal);
                        }
                        dialog.dismiss();
                    } else {
                        Toast.makeText(getContext(), "በቂ ባላንስ የለም!", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(getContext(), "እባክዎ ሁሉንም ቦታዎች ይሙሉ", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showCelebrationDialog(Goal goal) {
        new AlertDialog.Builder(requireContext())
            .setTitle("እንኳን ደስ አለዎት! 🎉")
            .setMessage("የ " + goal.getTitle() + " የቁጠባ ግብዎን በተሳካ ሁኔታ አሳክተዋል። አዲስ ባጅ (Badge) አግኝተዋል!")
            .setPositiveButton("ደስ ይላል!", null)
            .setIcon(android.R.drawable.btn_star_big_on)
            .show();
    }

    private class GoalAdapter extends RecyclerView.Adapter<GoalAdapter.ViewHolder> {
        private List<Goal> items;
        GoalAdapter(List<Goal> items) { this.items = items; }
        void updateList(List<Goal> newList) { this.items = newList; notifyDataSetChanged(); }

        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_goal_card, parent, false));
        }

        @Override public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Goal goal = items.get(position);
            holder.tvTitle.setText(goal.getTitle());
            holder.tvAmount.setText(String.format(Locale.getDefault(), "Target: %.2f ETB (Saved: %.2f)", goal.getTargetAmount(), goal.getSavedAmount()));
            
            int progress = (goal.getTargetAmount() > 0) ? (int) ((goal.getSavedAmount() / goal.getTargetAmount()) * 100) : 0;
            if (progress > 100) progress = 100;
            
            holder.progressBar.setProgress(progress);
            holder.tvPercent.setText(progress + "%");

            if (goal.getSavedAmount() >= goal.getTargetAmount()) {
                holder.ivBadge.setVisibility(View.VISIBLE);
                holder.tvPercent.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_yellow));
            } else {
                holder.ivBadge.setVisibility(View.GONE);
                holder.tvPercent.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_teal));
            }

            holder.btnUpdate.setOnClickListener(v -> showUpdateGoalDialog(goal));

            holder.itemView.setOnLongClickListener(v -> {
                String[] options = {"Edit Goal Info", "Delete Goal"};
                new AlertDialog.Builder(requireContext())
                        .setTitle("Options")
                        .setItems(options, (dialog, which) -> {
                            if (which == 0) {
                                showGoalDialog(goal);
                            } else {
                                new AlertDialog.Builder(requireContext())
                                        .setTitle("Delete Goal")
                                        .setMessage("Are you sure you want to delete '" + goal.getTitle() + "'?")
                                        .setPositiveButton("Delete", (d, w) -> viewModel.deleteGoal(goal))
                                        .setNegativeButton("Cancel", null).show();
                            }
                        }).show();
                return true;
            });
        }

        @Override public int getItemCount() { return items.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvAmount, tvPercent, btnUpdate;
            ProgressBar progressBar;
            ImageView ivBadge;
            ViewHolder(View v) {
                super(v);
                tvTitle = v.findViewById(R.id.tvGoalName);
                tvAmount = v.findViewById(R.id.tvGoalAmount);
                tvPercent = v.findViewById(R.id.tvGoalPercent);
                progressBar = v.findViewById(R.id.pbGoal);
                ivBadge = v.findViewById(R.id.ivBadge);
                btnUpdate = v.findViewById(R.id.btnUpdateGoal);
            }
        }
    }
}
