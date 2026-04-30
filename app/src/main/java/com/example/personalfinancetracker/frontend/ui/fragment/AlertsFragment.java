package com.example.personalfinancetracker.frontend.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Budget;
import com.example.personalfinancetracker.backend.model.CategorySum;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import java.util.Locale;

public class AlertsFragment extends Fragment {

    private LinearLayout alertsContainer;
    private FinanceViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_alerts, container, false);
        alertsContainer = view.findViewById(R.id.alertsContainer);
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        
        observeAlerts();
        return view;
    }

    private void observeAlerts() {
        viewModel.getAllBudgets().observe(getViewLifecycleOwner(), budgets -> {
            viewModel.getExpenseSumByCategory().observe(getViewLifecycleOwner(), sums -> {
                alertsContainer.removeAllViews();
                boolean hasAlerts = false;
                
                if (budgets != null && sums != null) {
                    for (Budget b : budgets) {
                        for (CategorySum s : sums) {
                            if (b.getCategory().equalsIgnoreCase(s.category) && s.total > b.getLimitAmount()) {
                                addAlertCard(b.getCategory() + " Over Budget!", 
                                    String.format(Locale.getDefault(), "You spent $%.2f but your limit was $%.2f", s.total, b.getLimitAmount()),
                                    android.R.color.holo_red_dark, android.R.drawable.ic_dialog_alert);
                                hasAlerts = true;
                            }
                        }
                    }
                }
                
                if (!hasAlerts) {
                    showNoAlertsMessage();
                }
            });
        });
    }

    private void addAlertCard(String title, String message, int colorRes, int iconRes) {
        View card = getLayoutInflater().inflate(R.layout.item_alert_card, alertsContainer, false);
        ((TextView) card.findViewById(R.id.tvAlertTitle)).setText(title);
        ((TextView) card.findViewById(R.id.tvAlertDescription)).setText(message);
        ImageView icon = card.findViewById(R.id.ivAlertIcon);
        icon.setImageResource(iconRes);
        icon.setColorFilter(ContextCompat.getColor(requireContext(), colorRes));
        alertsContainer.addView(card);
    }

    private void showNoAlertsMessage() {
        TextView tv = new TextView(getContext());
        tv.setText("All clear! No pending alerts.");
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        tv.setPadding(32, 64, 32, 32);
        tv.setGravity(android.view.Gravity.CENTER);
        alertsContainer.addView(tv);
    }
}