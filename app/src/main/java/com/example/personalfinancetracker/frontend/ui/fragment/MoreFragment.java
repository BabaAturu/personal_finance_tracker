package com.example.personalfinancetracker.frontend.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.personalfinancetracker.R;

public class MoreFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_more, container, false);
        setupInteractivity(view);
        return view;
    }

    private void setupInteractivity(View view) {
        view.findViewById(R.id.btnCategories).setOnClickListener(v -> navigateTo(new BudgetFragment()));
        view.findViewById(R.id.btnAlerts).setOnClickListener(v -> navigateTo(new AlertsFragment()));
        view.findViewById(R.id.btnReports).setOnClickListener(v -> navigateTo(new ReportsFragment()));
        view.findViewById(R.id.btnCashFlow).setOnClickListener(v -> navigateTo(new CashFlowFragment()));
        view.findViewById(R.id.btnHistory).setOnClickListener(v -> navigateTo(new HistoryFragment()));
    }

    private void navigateTo(Fragment fragment) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}