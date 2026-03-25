package com.example.financetracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TransactionHistoryAdapter extends RecyclerView.Adapter<TransactionHistoryAdapter.ViewHolder> {

    private Context context;
    private List<TransactionModel> transactionList;
    private DatabaseHelper dbHelper;

    public TransactionHistoryAdapter(Context context, List<TransactionModel> transactionList, DatabaseHelper dbHelper) {
        this.context = context;
        this.transactionList = transactionList;
        this.dbHelper = dbHelper;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView amountText, descriptionText, typeText, dateText, categoryText;
        ImageView deleteIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            amountText = itemView.findViewById(R.id.amountText);
            descriptionText = itemView.findViewById(R.id.descriptionText);
            typeText = itemView.findViewById(R.id.typeText);
            dateText = itemView.findViewById(R.id.dateText);
            categoryText = itemView.findViewById(R.id.categoryText);
            deleteIcon = itemView.findViewById(R.id.deleteBtn);
        }
    }

    @NonNull
    @Override
    public TransactionHistoryAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionHistoryAdapter.ViewHolder holder, int position) {
        TransactionModel transaction = transactionList.get(position);

        holder.amountText.setText("₹" + transaction.getAmount());
        holder.descriptionText.setText(transaction.getDescription());
        holder.categoryText.setText("Category: " + transaction.getCategory());
        holder.typeText.setText(transaction.getType());
        holder.dateText.setText(transaction.getDate());

        holder.deleteIcon.setOnClickListener(view -> {
            dbHelper.deleteTransaction(transaction.getId());
            transactionList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, transactionList.size());
        });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public void updateList(List<TransactionModel> newList) {
        transactionList = newList;
        notifyDataSetChanged();
    }
}
