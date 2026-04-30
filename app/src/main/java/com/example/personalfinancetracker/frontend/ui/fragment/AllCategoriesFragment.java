package com.example.personalfinancetracker.frontend.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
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
import com.example.personalfinancetracker.backend.model.Category;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class AllCategoriesFragment extends Fragment {

    private FinanceViewModel viewModel;
    private RecyclerView rvCategories;
    private CategoryAdapter adapter;
    private TextView tabExpenses, tabIncome;
    private boolean isIncomeMode = false;
    private boolean isEditMode = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_all_categories, container, false);
        
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);
        
        initViews(view);
        setupTabs();
        observeData();
        
        return view;
    }

    private void initViews(View view) {
        rvCategories = view.findViewById(R.id.rvCategories);
        tabExpenses = view.findViewById(R.id.tabExpenses);
        tabIncome = view.findViewById(R.id.tabIncome);
        
        if (rvCategories != null) {
            rvCategories.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new CategoryAdapter(new ArrayList<>());
            rvCategories.setAdapter(adapter);
        }

        View btnBack = view.findViewById(R.id.btnBackCategories);
        if (btnBack != null) btnBack.setOnClickListener(v -> requireActivity().onBackPressed());
        
        View btnOk = view.findViewById(R.id.btnOkCategories);
        if (btnOk != null) btnOk.setOnClickListener(v -> requireActivity().onBackPressed());
        
        MaterialButton btnEdit = view.findViewById(R.id.btnEditMode);
        if (btnEdit != null) {
            btnEdit.setOnClickListener(v -> {
                isEditMode = !isEditMode;
                btnEdit.setText(isEditMode ? "Done" : "Edit");
                adapter.notifyDataSetChanged();
            });
        }

        View fabAdd = view.findViewById(R.id.fabAddCategory);
        if (fabAdd != null) fabAdd.setOnClickListener(v -> showAddCategoryDialog());
    }

    private void setupTabs() {
        if (tabExpenses != null) {
            tabExpenses.setOnClickListener(v -> {
                isIncomeMode = false;
                updateTabUI();
                observeData();
            });
        }

        if (tabIncome != null) {
            tabIncome.setOnClickListener(v -> {
                isIncomeMode = true;
                updateTabUI();
                observeData();
            });
        }
    }

    private void updateTabUI() {
        if (tabExpenses != null && tabIncome != null) {
            tabExpenses.setBackgroundResource(isIncomeMode ? 0 : R.drawable.bg_tab_active);
            tabExpenses.setTextColor(ContextCompat.getColor(requireContext(), isIncomeMode ? R.color.text_secondary : R.color.white));
            
            tabIncome.setBackgroundResource(isIncomeMode ? R.drawable.bg_tab_active : 0);
            tabIncome.setTextColor(ContextCompat.getColor(requireContext(), isIncomeMode ? R.color.white : R.color.text_secondary));
        }
    }

    private void observeData() {
        viewModel.getCategoriesByType(isIncomeMode).observe(getViewLifecycleOwner(), categories -> {
            if (categories != null) {
                adapter.updateList(categories);
            }
        });
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Add New " + (isIncomeMode ? "Income" : "Expense") + " Category");
        
        final EditText input = new EditText(requireContext());
        input.setHint("Enter Category Name");
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String categoryName = input.getText().toString().trim();
            if (!categoryName.isEmpty()) {
                // Default icon for newly added categories
                int iconRes = isIncomeMode ? android.R.drawable.ic_input_add : android.R.drawable.ic_menu_gallery;
                Category newCategory = new Category(categoryName, iconRes, isIncomeMode, "#00BCD4");
                viewModel.insertCategory(newCategory);
                Toast.makeText(getContext(), "Category Added", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
        private List<Category> items;

        public CategoryAdapter(List<Category> items) { this.items = (items != null) ? items : new ArrayList<>(); }

        public void updateList(List<Category> newList) {
            this.items = (newList != null) ? newList : new ArrayList<>();
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_list, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            if (position >= items.size()) return;
            Category item = items.get(position);
            holder.tvName.setText(item.getName());
            holder.ivIcon.setImageResource(item.getIconRes());
            
            // Edit mode logic: show delete button instead of drag handle
            if (holder.ivAction != null) {
                if (isEditMode) {
                    holder.ivAction.setImageResource(android.R.drawable.ic_menu_delete);
                    holder.ivAction.setOnClickListener(v -> {
                        new AlertDialog.Builder(requireContext())
                            .setTitle("Delete Category")
                            .setMessage("Are you sure you want to delete '" + item.getName() + "'?")
                            .setPositiveButton("Yes", (dialog, which) -> viewModel.deleteCategory(item))
                            .setNegativeButton("No", null)
                            .show();
                    });
                } else {
                    holder.ivAction.setImageResource(android.R.drawable.ic_menu_sort_by_size);
                    holder.ivAction.setOnClickListener(null);
                }
            }
        }

        @Override
        public int getItemCount() { return items.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivIcon, ivAction;
            TextView tvName;

            ViewHolder(View v) {
                super(v);
                ivIcon = v.findViewById(R.id.ivCategoryIcon);
                tvName = v.findViewById(R.id.tvCategoryName);
                ivAction = v.findViewById(R.id.ivDragHandle);
            }
        }
    }
}
