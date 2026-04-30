package com.example.personalfinancetracker.frontend.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Budget;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.example.personalfinancetracker.frontend.ui.components.DonutChartView;
import com.example.personalfinancetracker.frontend.ui.components.TrendChartView;
import com.example.personalfinancetracker.frontend.util.CurrencyManager;
import com.google.android.material.tabs.TabLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class ReportsFragment extends Fragment {

    private TextView tvTotalAmount;
    private LinearLayout categoryContainer;
    private DonutChartView donutChart;
    private TrendChartView trendChart;
    private FinanceViewModel viewModel;
    private View emptyStateView;
    private View mainReportContent;
    private boolean showingIncome = false;
    private int currentTimeFilter = 2; // Default to Monthly
    private Map<String, Budget> budgetMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reports, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        initViews(view);
        setupTabs(view);
        setupReportTypeTabs(view);

        View budgetHeader = view.findViewById(R.id.budgetSectionHeader);
        if (budgetHeader != null) {
            budgetHeader.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new BudgetFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        viewModel.getAllBudgets().observe(getViewLifecycleOwner(), budgets -> {
            if (budgets != null) {
                budgetMap.clear();
                for (Budget b : budgets) {
                    budgetMap.put(b.getCategory().toLowerCase().trim(), b);
                }
                refreshData();
            }
        });
        return view;
    }

    private void initViews(View view) {
        tvTotalAmount = view.findViewById(R.id.tvTotalAmount);
        categoryContainer = view.findViewById(R.id.categoryContainer);
        donutChart = view.findViewById(R.id.donutChart);
        trendChart = view.findViewById(R.id.trendChart);
        emptyStateView = view.findViewById(R.id.emptyStateView);
        mainReportContent = view.findViewById(R.id.mainReportContent);
    }

    private void setupReportTypeTabs(View view) {
        TabLayout tabs = view.findViewById(R.id.reportTypeTabs);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                showingIncome = tab.getPosition() == 1;
                refreshData();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupTabs(View view) {
        TabLayout tabs = view.findViewById(R.id.timeFilterTabs);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTimeFilter = tab.getPosition();
                refreshData();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void refreshData() {
        Calendar cal = Calendar.getInstance();
        long startTime;

        switch (currentTimeFilter) {
            case 0: // Daily
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                startTime = cal.getTimeInMillis();
                break;
            case 1: // Weekly
                cal.add(Calendar.DAY_OF_YEAR, -6);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                startTime = cal.getTimeInMillis();
                break;
            default: // Monthly
                cal.add(Calendar.DAY_OF_YEAR, -29);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                startTime = cal.getTimeInMillis();
                break;
        }

        final long finalStart = startTime;
        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) processData(transactions, finalStart);
        });
    }

    private void processData(List<Transaction> transactions, long startTime) {
        Map<String, Double> catSums = new HashMap<>();
        Map<String, Float> trendMap = new TreeMap<>();
        
        SimpleDateFormat sdf;
        Calendar walk = Calendar.getInstance();
        walk.setTimeInMillis(startTime);
        
        if (currentTimeFilter == 0) {
            sdf = new SimpleDateFormat("HH:00", Locale.getDefault());
            for (int i = 0; i < 24; i++) {
                trendMap.put(sdf.format(walk.getTime()), 0f);
                walk.add(Calendar.HOUR_OF_DAY, 1);
            }
        } else {
            sdf = new SimpleDateFormat("MM/dd", Locale.getDefault());
            int days = (currentTimeFilter == 1) ? 7 : 30;
            for (int i = 0; i < days; i++) {
                trendMap.put(sdf.format(walk.getTime()), 0f);
                walk.add(Calendar.DAY_OF_YEAR, 1);
            }
        }

        double totalETB = 0;
        int filteredCount = 0;
        for (Transaction t : transactions) {
            if (t.getDate() >= startTime && t.isIncome() == showingIncome) {
                filteredCount++;
                String normalizedCat = t.getCategory().trim();
                String keyToUse = normalizedCat;
                for (String key : catSums.keySet()) {
                    if (key.equalsIgnoreCase(normalizedCat)) {
                        keyToUse = key;
                        break;
                    }
                }
                
                catSums.put(keyToUse, catSums.getOrDefault(keyToUse, 0.0) + t.getAmount());
                totalETB += t.getAmount();
                
                String label = sdf.format(new Date(t.getDate()));
                if (trendMap.containsKey(label)) {
                    trendMap.put(label, trendMap.get(label) + (float) t.getAmount());
                }
            }
        }

        if (filteredCount == 0) {
            emptyStateView.setVisibility(View.VISIBLE);
            mainReportContent.setVisibility(View.GONE);
        } else {
            emptyStateView.setVisibility(View.GONE);
            mainReportContent.setVisibility(View.VISIBLE);
            updateUI(catSums, trendMap, totalETB);
        }
    }

    private void updateUI(Map<String, Double> catSums, Map<String, Float> trendMap, double totalETB) {
        List<DonutChartView.Segment> segments = new ArrayList<>();
        categoryContainer.removeAllViews();
        for (Map.Entry<String, Double> e : catSums.entrySet()) {
            int color = ContextCompat.getColor(requireContext(), getCategoryColor(e.getKey()));
            segments.add(new DonutChartView.Segment(color, e.getValue().floatValue()));
            addCategoryItem(e.getKey(), e.getValue(), getCategoryColor(e.getKey()));
        }
        donutChart.setData(segments);

        List<TrendChartView.DataPoint> points = new ArrayList<>();
        for (Map.Entry<String, Float> e : trendMap.entrySet()) {
            points.add(new TrendChartView.DataPoint(e.getKey(), e.getValue()));
        }
        trendChart.setData(points);

        tvTotalAmount.setText(CurrencyManager.formatAmount(requireContext(), totalETB));
    }

    private void addCategoryItem(String category, double amountETB, int colorRes) {
        View item = LayoutInflater.from(getContext()).inflate(R.layout.item_report_category, categoryContainer, false);
        ((TextView) item.findViewById(R.id.tvCategoryName)).setText(category);
        ((TextView) item.findViewById(R.id.tvCategoryAmount)).setText(CurrencyManager.formatAmount(requireContext(), amountETB));
        
        TextView tvBudgetStatus = item.findViewById(R.id.tvBudgetStatus);
        ProgressBar pbBudgetProgress = item.findViewById(R.id.pbBudgetProgress);
        
        Budget budget = budgetMap.get(category.toLowerCase().trim());
        
        if (budget != null) {
            double limitETB = budget.getLimitAmount();
            int percent = (int) ((amountETB / limitETB) * 100);
            
            tvBudgetStatus.setText(String.format(Locale.getDefault(), "Limit: %s (%d%%)", CurrencyManager.formatAmount(requireContext(), limitETB), percent));
            
            pbBudgetProgress.setVisibility(View.VISIBLE);
            pbBudgetProgress.setMax(100);
            pbBudgetProgress.setProgress(Math.min(percent, 100));
            
            if (amountETB > limitETB) {
                tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark));
                pbBudgetProgress.getProgressDrawable().setColorFilter(
                    ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark), 
                    android.graphics.PorterDuff.Mode.SRC_IN);
            } else {
                tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
                pbBudgetProgress.getProgressDrawable().setColorFilter(
                    ContextCompat.getColor(requireContext(), R.color.primary_teal), 
                    android.graphics.PorterDuff.Mode.SRC_IN);
            }
        } else {
            tvBudgetStatus.setText("No budget set");
            tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            pbBudgetProgress.setVisibility(View.GONE);
        }

        ImageView icon = item.findViewById(R.id.ivCategoryIcon);
        icon.setColorFilter(ContextCompat.getColor(requireContext(), colorRes));
        icon.setImageResource(getCategoryIcon(category));
        categoryContainer.addView(item);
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

    private int getCategoryIcon(String category) {
        String cat = category.toLowerCase().trim();
        if (cat.contains("food")) return android.R.drawable.ic_menu_gallery; // Placeholder
        if (cat.contains("shop")) return android.R.drawable.ic_menu_send;    // Placeholder
        if (cat.contains("transp")) return android.R.drawable.ic_menu_directions;
        if (cat.contains("health")) return android.R.drawable.ic_menu_mylocation;
        return android.R.drawable.ic_menu_help;
    }
}
