package com.example.personalfinancetracker.frontend.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.frontend.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> fullList;
    private List<Transaction> displayList;
    private OnTransactionLongClickListener longClickListener;

    public interface OnTransactionLongClickListener {
        void onTransactionLongClick(Transaction transaction);
    }

    public void setOnTransactionLongClickListener(OnTransactionLongClickListener listener) {
        this.longClickListener = listener;
    }

    public TransactionAdapter(List<Transaction> transactions) {
        this.fullList = new ArrayList<>(transactions);
        this.displayList = new ArrayList<>(transactions);
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = displayList.get(position);
        holder.tvTitle.setText(transaction.getTitle());
        holder.tvDate.setText(transaction.getDate());
        holder.tvAmount.setText(transaction.getAmount());
        
        // Dynamic Color Coding
        int amountColor = transaction.isIncome() ? R.color.primary_teal : R.color.cat_cafe;
        holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), amountColor));

        // Colorful Category Icon Logic
        int iconRes = getCategoryIcon(transaction.getCategory());
        int iconColor = getCategoryColor(transaction.getCategory());
        
        holder.ivIcon.setImageResource(iconRes);
        holder.ivIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), iconColor));

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onTransactionLongClick(transaction);
                return true;
            }
            return false;
        });
    }

    private int getCategoryIcon(String category) {
        if (category == null) return android.R.drawable.ic_menu_help;
        String cat = category.toLowerCase();
        if (cat.contains("food")) return android.R.drawable.ic_menu_gallery;
        if (cat.contains("shop")) return android.R.drawable.ic_menu_send;
        if (cat.contains("util")) return android.R.drawable.ic_menu_preferences;
        if (cat.contains("auto") || cat.contains("trans")) return android.R.drawable.ic_menu_directions;
        if (cat.contains("gas")) return android.R.drawable.ic_menu_compass;
        if (cat.contains("grocer")) return android.R.drawable.ic_menu_sort_by_size;
        if (cat.contains("edu")) return android.R.drawable.ic_menu_manage;
        if (cat.contains("health")) return android.R.drawable.ic_menu_info_details;
        return android.R.drawable.ic_menu_help;
    }

    private int getCategoryColor(String category) {
        if (category == null) return R.color.text_secondary;
        String cat = category.toLowerCase();
        if (cat.contains("food") || cat.contains("cafe")) return R.color.cat_travelling;
        if (cat.contains("shop") || cat.contains("clothing")) return R.color.cat_car;
        if (cat.contains("util") || cat.contains("house") || cat.contains("grocer")) return R.color.cat_home;
        if (cat.contains("edu") || cat.contains("sub")) return R.color.cat_education;
        if (cat.contains("trans") || cat.contains("auto") || cat.contains("gas")) return R.color.cat_cafe;
        if (cat.contains("health") || cat.contains("care")) return R.color.cat_clothing;
        
        int[] colors = {
            R.color.cat_travelling, R.color.cat_car, R.color.cat_home, 
            R.color.cat_education, R.color.cat_cafe, R.color.cat_clothing, 
            R.color.primary_teal, R.color.accent_yellow
        };
        return colors[Math.abs(category.hashCode()) % colors.length];
    }

    @Override
    public int getItemCount() {
        return displayList.size();
    }

    public void updateData(List<Transaction> newList) {
        fullList.clear();
        fullList.addAll(newList);
        displayList.clear();
        displayList.addAll(newList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        displayList.clear();
        if (query.isEmpty()) {
            displayList.addAll(fullList);
        } else {
            String filterPattern = query.toLowerCase().trim();
            for (Transaction item : fullList) {
                if (item.getTitle().toLowerCase().contains(filterPattern)) {
                    displayList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvTitle, tvDate, tvAmount;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivTransactionIcon);
            tvTitle = itemView.findViewById(R.id.tvTransactionTitle);
            tvDate = itemView.findViewById(R.id.tvTransactionDate);
            tvAmount = itemView.findViewById(R.id.tvTransactionAmount);
        }
    }
}