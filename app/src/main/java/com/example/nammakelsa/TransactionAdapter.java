package com.example.nammakelsa;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<Transaction> transactions;

    public TransactionAdapter(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactions.get(position);
        holder.tvTitle.setText(transaction.getTitle());
        holder.tvDate.setText(transaction.getDate());
        holder.tvLocation.setText(transaction.getLocation());
        holder.tvAmount.setText((transaction.isIncome() ? "+ " : "- ") + transaction.getAmount());
        
        if (transaction.isIncome()) {
            holder.tvAmount.setTextColor(holder.itemView.getResources().getColor(R.color.status_green));
            holder.ivType.setImageResource(R.drawable.ic_income);
            holder.ivType.setBackgroundResource(R.drawable.brand_green_light);
        } else {
            holder.tvAmount.setTextColor(holder.itemView.getResources().getColor(R.color.status_red));
            holder.ivType.setImageResource(R.drawable.ic_outcome);
            holder.ivType.setBackgroundResource(R.drawable.edit_text_background); // Something light grey
        }
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvLocation, tvAmount;
        ImageView ivType;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_transaction_title);
            tvDate = itemView.findViewById(R.id.tv_transaction_date);
            tvLocation = itemView.findViewById(R.id.tv_transaction_location);
            tvAmount = itemView.findViewById(R.id.tv_transaction_amount);
            ivType = itemView.findViewById(R.id.iv_transaction_type);
        }
    }
}
