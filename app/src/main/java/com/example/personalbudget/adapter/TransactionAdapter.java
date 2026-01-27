package com.example.personalbudget.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalbudget.R;
import com.example.personalbudget.entity.Transaction;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for displaying transaction list
 * Implements transaction display with proper formatting
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {
    
    private List<Transaction> transactions;
    private OnTransactionClickListener listener;
    
    public interface OnTransactionClickListener {
        void onTransactionClick(Transaction transaction);
        void onTransactionLongClick(Transaction transaction);
    }
    
    public TransactionAdapter(OnTransactionClickListener listener) {
        this.transactions = new ArrayList<>();
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = transactions.get(position);
        holder.bind(transaction, listener);
    }
    
    @Override
    public int getItemCount() {
        return transactions.size();
    }
    
    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions != null ? transactions : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        
        private TextView typeTextView;
        private TextView categoryTextView;
        private TextView amountTextView;
        private TextView dateTextView;
        private TextView noteTextView;
        
        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            typeTextView = itemView.findViewById(R.id.typeTextView);
            categoryTextView = itemView.findViewById(R.id.categoryTextView);
            amountTextView = itemView.findViewById(R.id.amountTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            noteTextView = itemView.findViewById(R.id.noteTextView);
        }
        
        public void bind(Transaction transaction, OnTransactionClickListener listener) {
            // Set transaction type
            typeTextView.setText(transaction.getType());
            
            // Set category
            categoryTextView.setText(transaction.getCategory());
            
            // Set amount with proper formatting and color
            double amount = transaction.getAmount();
            String formattedAmount = formatCurrency(amount);
            amountTextView.setText(formattedAmount);
            
            // Set color based on transaction type
            if (transaction.isIncome()) {
                amountTextView.setTextColor(itemView.getContext().getResources()
                    .getColor(android.R.color.holo_green_dark));
            } else {
                amountTextView.setTextColor(itemView.getContext().getResources()
                    .getColor(android.R.color.holo_red_dark));
            }
            
            // Set date
            String formattedDate = formatDate(transaction.getDate());
            dateTextView.setText(formattedDate);
            
            // Set note (if available)
            if (transaction.getNote() != null && !transaction.getNote().isEmpty()) {
                noteTextView.setText(transaction.getNote());
                noteTextView.setVisibility(View.VISIBLE);
            } else {
                noteTextView.setVisibility(View.GONE);
            }
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTransactionClick(transaction);
                }
            });
            
            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onTransactionLongClick(transaction);
                }
                return true;
            });
        }
        
        private String formatCurrency(double amount) {
            NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
            return "Tsh " + formatter.format(amount);
        }
        
        private String formatDate(long timestamp) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        }
    }
}
