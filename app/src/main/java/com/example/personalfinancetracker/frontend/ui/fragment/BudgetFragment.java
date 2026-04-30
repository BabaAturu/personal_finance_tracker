package com.example.personalfinancetracker.frontend.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AutoCompleteTextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Budget;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;
import androidx.recyclerview.widget.GridLayoutManager;
import android.widget.ImageView;
import java.util.ArrayList;
import java.util.List;

public class BudgetFragment extends Fragment {

    private FinanceViewModel viewModel;
    private AutoCompleteTextView etCategory;
    private TextInputEditText etLimit;
    private BudgetAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_budget, container, false);
        
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        
        etCategory = view.findViewById(R.id.etBudgetCategory);
        etLimit = view.findViewById(R.id.etBudgetLimit);
        Button btnSave = view.findViewById(R.id.btnSaveBudget);
        RecyclerView rvBudgets = view.findViewById(R.id.rvBudgets);

        etCategory.setOnClickListener(v -> showCategoryPicker());

        btnSave.setOnClickListener(v -> saveBudget());

        rvBudgets.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BudgetAdapter();
        rvBudgets.setAdapter(adapter);

        viewModel.getAllBudgets().observe(getViewLifecycleOwner(), budgets -> {
            adapter.setBudgets(budgets);
        });

        return view;
    }

    private void showCategoryPicker() {
        BottomSheetDialog sheet = new BottomSheetDialog(requireContext());
        View content = getLayoutInflater().inflate(R.layout.sheet_category_picker, null);
        RecyclerView rv = content.findViewById(R.id.rvCategoryPicker);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 3));
        
        String[] categories = new String[]{"Food", "Shopping", "Utilities", "Gas", "Groceries", "Transport", "Healthcare", "Education", "Personal Care", "Housing", "Entertainment", "Others"};
        int[] icons = new int[]{
            android.R.drawable.ic_menu_gallery, android.R.drawable.ic_menu_send,
            android.R.drawable.ic_menu_preferences, android.R.drawable.ic_menu_compass,
            android.R.drawable.ic_menu_sort_by_size, android.R.drawable.ic_menu_directions,
            android.R.drawable.ic_menu_info_details, android.R.drawable.ic_menu_agenda,
            android.R.drawable.ic_menu_manage, android.R.drawable.ic_menu_myplaces,
            android.R.drawable.ic_menu_week, android.R.drawable.ic_menu_help
        };
        
        rv.setAdapter(new CategoryOptionAdapter(categories, icons, name -> {
            etCategory.setText(name);
            sheet.dismiss();
        }));
        
        sheet.setContentView(content);
        sheet.show();
    }

    private void saveBudget() {
        String category = etCategory.getText().toString();
        String limitStr = etLimit.getText().toString();

        if (!category.isEmpty() && !limitStr.isEmpty()) {
            try {
                double limit = Double.parseDouble(limitStr);
                Budget budget = new Budget(category, limit, 0.0);
                viewModel.insertBudget(budget);
                Toast.makeText(getContext(), "Budget set for " + category, Toast.LENGTH_SHORT).show();
                etCategory.setText("");
                etLimit.setText("");
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
        }
    }

    private static class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.VH> {
        private List<Budget> budgets = new ArrayList<>();
        void setBudgets(List<Budget> budgets) { this.budgets = budgets; notifyDataSetChanged(); }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new VH(v);
        }
        @Override public void onBindViewHolder(@NonNull VH holder, int position) {
            Budget b = budgets.get(position);
            holder.t1.setText(b.getCategory());
            holder.t1.setTextColor(android.graphics.Color.WHITE);
            holder.t2.setText("Limit: $" + b.getLimitAmount());
            holder.t2.setTextColor(android.graphics.Color.LTGRAY);
        }
        @Override public int getItemCount() { return budgets.size(); }
        static class VH extends RecyclerView.ViewHolder {
            TextView t1, t2;
            VH(View v) { super(v); t1 = v.findViewById(android.R.id.text1); t2 = v.findViewById(android.R.id.text2); }
        }
    }

    private static class CategoryOptionAdapter extends RecyclerView.Adapter<CategoryOptionAdapter.VH> {
        interface OnPick { void pick(String name); }
        private final String[] names;
        private final int[] icons;
        private final OnPick onPick;
        CategoryOptionAdapter(String[] names, int[] icons, OnPick onPick) { this.names = names; this.icons = icons; this.onPick = onPick; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_option, parent, false);
            return new VH(v);
        }
        @Override public void onBindViewHolder(@NonNull VH holder, int position) {
            holder.icon.setImageResource(icons[Math.min(position, icons.length - 1)]);
            holder.title.setText(names[position]);
            holder.itemView.setOnClickListener(v -> onPick.pick(names[position]));
        }
        @Override public int getItemCount() { return names.length; }
        static class VH extends RecyclerView.ViewHolder {
            ImageView icon; TextView title;
            VH(View v) { super(v); icon = v.findViewById(R.id.ivIcon); title = v.findViewById(R.id.tvTitle); }
        }
    }
}