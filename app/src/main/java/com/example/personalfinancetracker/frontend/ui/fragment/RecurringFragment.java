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

public class RecurringFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recurring, container, false);
        setupInteractivity(view);
        return view;
    }

    private void setupInteractivity(View view) {
        view.findViewById(R.id.btnAddRecurring).setOnClickListener(v -> 
            Toast.makeText(getContext(), "Add New Subscription Clicked", Toast.LENGTH_SHORT).show());
    }
}