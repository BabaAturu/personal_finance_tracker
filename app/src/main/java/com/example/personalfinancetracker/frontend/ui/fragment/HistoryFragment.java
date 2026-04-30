package com.example.personalfinancetracker.frontend.ui.fragment;

import android.os.Bundle;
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
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HistoryFragment extends Fragment {

    private LinearLayout topCategoriesContainer;
    private FinanceViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);
        
        topCategoriesContainer = view.findViewById(R.id.topCategoriesContainer);
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            }
        });

        observeData();
        
        return view;
    }

    private void observeData() {
        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                processAndDisplayTopCategories(transactions);
            }
        });
    }

    private void processAndDisplayTopCategories(List<Transaction> transactions) {
        Map<String, Double> categorySums = new HashMap<>();
        for (Transaction t : transactions) {
            if (!t.isIncome()) {
                String cat = t.getCategory().trim();
                categorySums.put(cat, categorySums.getOrDefault(cat, 0.0) + t.getAmount());
            }
        }

        // Sort by amount descending
        List<Map.Entry<String, Double>> sortedList = new ArrayList<>(categorySums.entrySet());
        Collections.sort(sortedList, (e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        topCategoriesContainer.removeAllViews();
        for (Map.Entry<String, Double> entry : sortedList) {
            addCategoryItem(entry.getKey(), entry.getValue());
        }
    }

    private void addCategoryItem(String category, double amount) {
        View item = LayoutInflater.from(getContext()).inflate(R.layout.item_report_category, topCategoriesContainer, false);
        
        TextView tvName = item.findViewById(R.id.tvCategoryName);
        TextView tvAmount = item.findViewById(R.id.tvCategoryAmount);
        ImageView ivIcon = item.findViewById(R.id.ivCategoryIcon);
        
        tvName.setText(category);
        tvAmount.setText(String.format(Locale.getDefault(), "$%.2f", amount));
        
        int colorRes = getCategoryColor(category);
        ivIcon.setImageResource(getCategoryIcon(category));
        ivIcon.setColorFilter(ContextCompat.getColor(requireContext(), colorRes));
        
        // Remove progress bar and budget status for this specific view if needed, 
        // or just leave them as they provide extra info
        item.findViewById(R.id.pbBudgetProgress).setVisibility(View.GONE);
        item.findViewById(R.id.tvBudgetStatus).setVisibility(View.GONE);

        topCategoriesContainer.addView(item);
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
        if (cat.contains("food")) return android.R.drawable.ic_menu_gallery;
        if (cat.contains("shop")) return android.R.drawable.ic_menu_send;
        if (cat.contains("transp") || cat.contains("car")) return android.R.drawable.ic_menu_directions;
        if (cat.contains("health")) return android.R.drawable.ic_menu_mylocation;
        return android.R.drawable.ic_menu_help;
    }
}
