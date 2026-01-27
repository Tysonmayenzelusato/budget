package com.example.personalbudget.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalbudget.R;
import com.example.personalbudget.entity.MonthlySummary;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for displaying monthly summary list
 * Shows monthly financial data in a card format
 */
public class MonthlySummaryAdapter extends RecyclerView.Adapter<MonthlySummaryAdapter.MonthlySummaryViewHolder> {
    
    private List<MonthlySummary> monthlySummaries;
    
    public MonthlySummaryAdapter() {
        this.monthlySummaries = new ArrayList<>();
    }
    
    @NonNull
    @Override
    public MonthlySummaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_monthly_summary, parent, false);
        return new MonthlySummaryViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MonthlySummaryViewHolder holder, int position) {
        MonthlySummary summary = monthlySummaries.get(position);
        holder.bind(summary);
    }
    
    @Override
    public int getItemCount() {
        return monthlySummaries.size();
    }
    
    public void setMonthlySummaries(List<MonthlySummary> monthlySummaries) {
        this.monthlySummaries = monthlySummaries != null ? monthlySummaries : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    public static class MonthlySummaryViewHolder extends RecyclerView.ViewHolder {
        
        private TextView monthNameTextView;
        private TextView incomeTextView;
        private TextView expensesTextView;
        private TextView balanceTextView;
        private TextView budgetTextView;
        private TextView budgetStatusTextView;
        private TextView transactionCountTextView;
        
        public MonthlySummaryViewHolder(@NonNull View itemView) {
            super(itemView);
            monthNameTextView = itemView.findViewById(R.id.monthNameTextView);
            incomeTextView = itemView.findViewById(R.id.incomeTextView);
            expensesTextView = itemView.findViewById(R.id.expensesTextView);
            balanceTextView = itemView.findViewById(R.id.balanceTextView);
            budgetTextView = itemView.findViewById(R.id.budgetTextView);
            budgetStatusTextView = itemView.findViewById(R.id.budgetStatusTextView);
            transactionCountTextView = itemView.findViewById(R.id.transactionCountTextView);
        }
        
        public void bind(MonthlySummary summary) {
            // Set month name
            monthNameTextView.setText(summary.getDisplayName());
            
            // Set income
            incomeTextView.setText(formatCurrency(summary.getTotalIncome()));
            incomeTextView.setTextColor(itemView.getContext().getResources()
                .getColor(android.R.color.holo_green_dark));
            
            // Set expenses
            expensesTextView.setText(formatCurrency(summary.getTotalExpenses()));
            expensesTextView.setTextColor(itemView.getContext().getResources()
                .getColor(android.R.color.holo_red_dark));
            
            // Set balance
            double balance = summary.getBalance();
            balanceTextView.setText(formatCurrency(balance));
            if (balance >= 0) {
                balanceTextView.setTextColor(itemView.getContext().getResources()
                    .getColor(android.R.color.holo_green_dark));
            } else {
                balanceTextView.setTextColor(itemView.getContext().getResources()
                    .getColor(android.R.color.holo_red_dark));
            }
            
            // Set budget information
            if (summary.getBudgetLimit() > 0) {
                budgetTextView.setText(formatCurrency(summary.getBudgetLimit()));
                budgetTextView.setVisibility(View.VISIBLE);
                
                // Set budget status
                if (summary.isOverBudget()) {
                    budgetStatusTextView.setText("Over Budget");
                    budgetStatusTextView.setTextColor(itemView.getContext().getResources()
                        .getColor(android.R.color.holo_red_dark));
                } else {
                    budgetStatusTextView.setText("Within Budget");
                    budgetStatusTextView.setTextColor(itemView.getContext().getResources()
                        .getColor(android.R.color.holo_green_dark));
                }
                budgetStatusTextView.setVisibility(View.VISIBLE);
            } else {
                budgetTextView.setVisibility(View.GONE);
                budgetStatusTextView.setVisibility(View.GONE);
            }
            
            // Set transaction count
            transactionCountTextView.setText(summary.getTransactionCount() + " transactions");
        }
        
        private String formatCurrency(double amount) {
            NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
            return "Tsh " + formatter.format(amount);
        }
    }
}
