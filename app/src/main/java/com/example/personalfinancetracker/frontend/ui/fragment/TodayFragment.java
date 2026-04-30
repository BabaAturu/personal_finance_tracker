package com.example.personalfinancetracker.frontend.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.example.personalfinancetracker.frontend.adapter.TransactionAdapter;
import com.example.personalfinancetracker.frontend.model.Transaction;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TodayFragment extends Fragment {

    private TransactionAdapter adapter;
    private List<Transaction> transactionList = new ArrayList<>();
    private FinanceViewModel viewModel;
    private List<com.example.personalfinancetracker.backend.model.Transaction> backendTransactions = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_today, container, false);
        
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        setupRecyclerView(view);
        setupSearch(view);
        observeTransactions();
        
        return view;
    }

    private void observeTransactions() {
        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                backendTransactions = transactions;
                List<Transaction> newList = new ArrayList<>();
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
                for (com.example.personalfinancetracker.backend.model.Transaction t : transactions) {
                    String formattedDate = dateFormat.format(new Date(t.getDate()));
                    String amountPrefix = t.isIncome() ? "+$" : "-$";
                    newList.add(new Transaction(
                            t.getId(),
                            t.getTitle(),
                            formattedDate,
                            amountPrefix + String.format(Locale.getDefault(), "%.2f", t.getAmount()),
                            t.getCategory(),
                            t.isIncome()
                    ));
                }
                adapter.updateData(newList);
            }
        });
    }

    private void setupRecyclerView(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.rvTransactions);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new TransactionAdapter(transactionList);
        adapter.setOnTransactionLongClickListener(transaction -> {
            showOptionsDialog(transaction);
        });
        recyclerView.setAdapter(adapter);
    }

    private void showOptionsDialog(Transaction transaction) {
        String[] options = {"Delete"}; // Edit logic can be added later as it needs complex UI sync
        new AlertDialog.Builder(requireContext())
                .setTitle("Transaction Options")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        confirmDelete(transaction);
                    }
                }).show();
    }

    private void confirmDelete(Transaction t) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Transaction")
                .setMessage("Are you sure you want to delete this " + (t.isIncome() ? "income" : "expense") + "?")
                .setPositiveButton("Delete", (d, w) -> {
                    for (com.example.personalfinancetracker.backend.model.Transaction bt : backendTransactions) {
                        if (bt.getId() == t.getId()) {
                            viewModel.deleteTransaction(bt);
                            Toast.makeText(getContext(), "Transaction deleted", Toast.LENGTH_SHORT).show();
                            break;
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupSearch(View view) {
        SearchView searchView = view.findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });
    }
}
