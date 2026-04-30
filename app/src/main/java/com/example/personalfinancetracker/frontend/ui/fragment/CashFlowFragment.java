package com.example.personalfinancetracker.frontend.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.personalfinancetracker.R;

public class CashFlowFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cash_flow, container, false);
        setupInteractivity(view);
        return view;
    }

    private void setupInteractivity(View view) {
        View addEntry = view.findViewById(R.id.btnAddEntry);
        if (addEntry != null) {
            addEntry.setOnClickListener(v -> 
                Toast.makeText(getContext(), "Add New Cash Flow Entry", Toast.LENGTH_SHORT).show());
        }
    }
}