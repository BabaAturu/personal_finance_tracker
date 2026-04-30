package com.example.personalfinancetracker.frontend.ui.fragment;

import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Account;
import com.example.personalfinancetracker.backend.model.Budget;
import com.example.personalfinancetracker.backend.model.Debt;
import com.example.personalfinancetracker.backend.model.Goal;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.example.personalfinancetracker.frontend.ui.components.DonutChartView;
import com.example.personalfinancetracker.frontend.util.CurrencyManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    private FinanceViewModel viewModel;
    private TextView tvTotalAssets, tvIncomeAmount, tvExpenseAmount, tvWelcome, tvNoTransactions;
    private TextView tvHealthScoreValue, tvHealthFeedback, tvDebtLabel;
    private LinearLayout recentTransactionsContainer;
    private DonutChartView donutChart;
    private View emptyChartState;
    private ViewPager2 vpTips;
    private TextView tvTotalGoals, tvTotalDebt;
    private TabLayout tlTipsIndicator;
    private List<Transaction> currentTransactions = new ArrayList<>();
    private List<Budget> currentBudgets = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        
        initViews(view);
        observeData();
        setupTipsSlider();
        
        if (getContext() != null) {
            CurrencyManager.updateRatesFromServer(getContext());
        }
        
        return view;
    }

    private void initViews(View view) {
        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvTotalAssets = view.findViewById(R.id.tvTotalAssets);
        tvIncomeAmount = view.findViewById(R.id.tvIncomeAmount);
        tvExpenseAmount = view.findViewById(R.id.tvExpenseAmount);
        tvTotalGoals = view.findViewById(R.id.tvTotalGoals);
        tvTotalDebt = view.findViewById(R.id.tvTotalDebt);
        tvDebtLabel = view.findViewById(R.id.tvDebtLabel);
        donutChart = view.findViewById(R.id.donutChart);
        emptyChartState = view.findViewById(R.id.emptyChartState);
        recentTransactionsContainer = view.findViewById(R.id.recentTransactionsContainer);
        tvNoTransactions = view.findViewById(R.id.tvNoTransactions);
        tvHealthScoreValue = view.findViewById(R.id.tvHealthScoreValue);
        tvHealthFeedback = view.findViewById(R.id.tvHealthFeedback);
        vpTips = view.findViewById(R.id.vpTips);
        tlTipsIndicator = view.findViewById(R.id.tlTipsIndicator);
    }

    private void setupTipsSlider() {
        List<Integer> tips = new ArrayList<>();
        tips.add(R.string.tip_50_30_20);
        tips.add(R.string.tip_saving);
        tips.add(R.string.tip_budgeting);
        tips.add(R.string.tip_investment);
        tips.add(R.string.tip_telebirr_save);
        tips.add(R.string.tip_mpesa_et);
        tips.add(R.string.tip_cbe_birr);
        tips.add(R.string.tip_bank_saving);
        tips.add(R.string.tip_tax_info);
        tips.add(R.string.financial_tips);

        TipsAdapter adapter = new TipsAdapter(tips);
        vpTips.setAdapter(adapter);

        new TabLayoutMediator(tlTipsIndicator, vpTips, (tab, position) -> {}).attach();
    }

    private void observeData() {
        viewModel.getUserProfile().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                tvWelcome.setText(getString(R.string.welcome_back, user.getFullName()));
            } else {
                tvWelcome.setText(getString(R.string.welcome_back, "User"));
            }
        });

        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            if (accounts != null && getContext() != null) {
                double totalBalanceETB = 0;
                for (Account acc : accounts) {
                    totalBalanceETB += CurrencyManager.convertToETB(getContext(), acc.getBalance(), acc.getCurrency());
                }
                tvTotalAssets.setText(CurrencyManager.formatAmount(getContext(), totalBalanceETB));
                
                // Color formatting for balance
                if (totalBalanceETB < 0) {
                    tvTotalAssets.setTextColor(ContextCompat.getColor(requireContext(), R.color.cat_food));
                } else {
                    tvTotalAssets.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
                }
            }
        });

        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                currentTransactions = transactions;
                updateUI(transactions);
                updateRecentTransactions(transactions);
                updateHealthScore();
            }
        });

        viewModel.getAllBudgets().observe(getViewLifecycleOwner(), budgets -> {
            if (budgets != null) {
                currentBudgets = budgets;
                updateHealthScore();
            }
        });

        viewModel.getAllGoals().observe(getViewLifecycleOwner(), goals -> {
            if (goals != null && getContext() != null) {
                double totalSaved = 0;
                for (Goal goal : goals) {
                    totalSaved += goal.getSavedAmount();
                }
                tvTotalGoals.setText(CurrencyManager.formatAmount(getContext(), totalSaved));
            }
        });

        viewModel.getAllDebts().observe(getViewLifecycleOwner(), debts -> {
            if (debts != null && getContext() != null) {
                double totalBorrowed = 0;
                double totalLent = 0;
                for (Debt d : debts) {
                    if (!d.isSettled()) {
                        if (d.isLent()) {
                            totalLent += d.getAmount();
                        } else {
                            totalBorrowed += d.getAmount();
                        }
                    }
                }
                
                tvTotalDebt.setText(CurrencyManager.formatAmount(getContext(), totalBorrowed));
                
                if (tvDebtLabel != null) {
                    if (totalLent > 0) {
                        String lentValue = CurrencyManager.formatAmount(getContext(), totalLent);
                        String labelText = getString(R.string.debt) + " (Lent: " + lentValue + ")";
                        
                        SpannableStringBuilder builder = new SpannableStringBuilder(labelText);
                        int start = labelText.indexOf("(Lent:");
                        if (start != -1) {
                            builder.setSpan(new ForegroundColorSpan(
                                    ContextCompat.getColor(requireContext(), R.color.primary_teal)),
                                    start, labelText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        }
                        tvDebtLabel.setText(builder);
                    } else {
                        tvDebtLabel.setText(R.string.debt);
                    }
                }
            }
        });
    }

    private void updateHealthScore() {
        if (tvHealthScoreValue == null || tvHealthFeedback == null || !isAdded()) return;

        double usageRatio = 0;
        boolean hasData = false;

        if (currentBudgets != null && !currentBudgets.isEmpty()) {
            hasData = true;
            double totalLimit = 0;
            double totalSpent = 0;
            for (Budget b : currentBudgets) {
                totalLimit += b.getLimitAmount();
                totalSpent += b.getSpent();
            }
            usageRatio = (totalLimit == 0) ? 0 : totalSpent / totalLimit;
        } else if (currentTransactions != null && !currentTransactions.isEmpty()) {
            double totalIncome = 0;
            double totalExpense = 0;
            for (Transaction t : currentTransactions) {
                if (t.isIncome()) totalIncome += t.getAmount();
                else totalExpense += t.getAmount();
            }
            if (totalIncome > 0 || totalExpense > 0) {
                hasData = true;
                usageRatio = (totalIncome == 0) ? 2.0 : totalExpense / totalIncome;
            }
        }

        if (!hasData) {
            tvHealthScoreValue.setText("--");
            tvHealthFeedback.setText(R.string.health_no_data);
            return;
        }

        int score = (int) (100 - (usageRatio * 50));
        score = Math.max(0, Math.min(100, score));
        tvHealthScoreValue.setText(score + "%");

        if (usageRatio <= 0.7) {
            tvHealthFeedback.setText(R.string.health_good);
            tvHealthScoreValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_teal));
        } else if (usageRatio <= 1.0) {
            tvHealthFeedback.setText(R.string.health_fair);
            tvHealthScoreValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_yellow));
        } else {
            tvHealthFeedback.setText(R.string.health_warning);
            tvHealthScoreValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.cat_food));
        }
    }

    private void updateUI(List<Transaction> transactions) {
        double totalIncomeETB = 0;
        double totalExpenseETB = 0;
        Map<String, Double> categoryTotals = new HashMap<>();

        for (Transaction t : transactions) {
            if (t.isIncome()) totalIncomeETB += t.getAmount();
            else {
                totalExpenseETB += t.getAmount();
                String cat = t.getCategory().toLowerCase().trim();
                categoryTotals.put(cat, categoryTotals.getOrDefault(cat, 0.0) + t.getAmount());
            }
        }

        if (getContext() != null) {
            tvIncomeAmount.setText("+" + CurrencyManager.formatAmount(getContext(), totalIncomeETB));
            tvExpenseAmount.setText("-" + CurrencyManager.formatAmount(getContext(), totalExpenseETB));
        }

        if (categoryTotals.isEmpty()) {
            donutChart.setVisibility(View.GONE);
            emptyChartState.setVisibility(View.VISIBLE);
        } else {
            donutChart.setVisibility(View.VISIBLE);
            emptyChartState.setVisibility(View.GONE);
            List<DonutChartView.Segment> segments = new ArrayList<>();
            for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
                int color = ContextCompat.getColor(requireContext(), getCategoryColor(entry.getKey()));
                segments.add(new DonutChartView.Segment(color, entry.getValue().floatValue()));
            }
            donutChart.setData(segments);
        }
    }

    private void updateRecentTransactions(List<Transaction> transactions) {
        recentTransactionsContainer.removeAllViews();
        if (transactions.isEmpty()) {
            tvNoTransactions.setVisibility(View.VISIBLE);
            return;
        }
        tvNoTransactions.setVisibility(View.GONE);
        List<Transaction> recent = new ArrayList<>(transactions);
        Collections.sort(recent, (t1, t2) -> Long.compare(t2.getDate(), t1.getDate()));
        int count = Math.min(recent.size(), 5);
        for (int i = 0; i < count; i++) addTransactionItem(recent.get(i));
    }

    private void addTransactionItem(Transaction t) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.item_transaction, recentTransactionsContainer, false);
        TextView tvTitle = view.findViewById(R.id.tvTransactionTitle);
        TextView tvDate = view.findViewById(R.id.tvTransactionDate);
        TextView tvAmount = view.findViewById(R.id.tvTransactionAmount);
        ImageView ivIcon = view.findViewById(R.id.ivTransactionIcon);

        tvTitle.setText(t.getTitle());
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
        tvDate.setText(sdf.format(new Date(t.getDate())));
        
        String amountStr = CurrencyManager.formatAmount(requireContext(), t.getAmount());
        if (t.isIncome()) {
            tvAmount.setText("+" + amountStr);
            tvAmount.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_teal));
            ivIcon.setImageResource(android.R.drawable.ic_input_add); 
            ivIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.primary_teal));
        } else {
            tvAmount.setText("-" + amountStr);
            tvAmount.setTextColor(ContextCompat.getColor(requireContext(), R.color.cat_food));
            ivIcon.setImageResource(android.R.drawable.ic_delete);
            ivIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.cat_food));
        }
        recentTransactionsContainer.addView(view);
    }

    private int getCategoryColor(String category) {
        String cat = category.toLowerCase().trim();
        if (cat.contains("food") || cat.contains("restaur") || cat.contains("eat")) return R.color.cat_food;
        if (cat.contains("shop") || cat.contains("cloth") || cat.contains("buy")) return R.color.cat_shopping;
        if (cat.contains("transp") || cat.contains("fuel") || cat.contains("gas") || cat.contains("car")) return R.color.cat_transport;
        if (cat.contains("entert") || cat.contains("movie") || cat.contains("game")) return R.color.cat_entertainment;
        if (cat.contains("edu") || cat.contains("school") || cat.contains("book")) return R.color.cat_education;
        if (cat.contains("health") || cat.contains("med") || cat.contains("gym")) return R.color.cat_health;
        if (cat.contains("util") || cat.contains("bill") || cat.contains("rent") || cat.contains("water") || cat.contains("elect")) return R.color.cat_utilities;
        if (cat.contains("trav") || cat.contains("trip") || cat.contains("hotel") || cat.contains("flight")) return R.color.cat_travel;
        return R.color.cat_other;
    }

    private class TipsAdapter extends RecyclerView.Adapter<TipsAdapter.ViewHolder> {
        private final List<Integer> tips;
        TipsAdapter(List<Integer> tips) { this.tips = tips; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_financial_tip, parent, false));
        }
        @Override public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.tvTipText.setText(tips.get(position));
        }
        @Override public int getItemCount() { return tips.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTipText;
            ViewHolder(View itemView) {
                super(itemView);
                tvTipText = itemView.findViewById(R.id.tvTipText);
            }
        }
    }
}
