package com.example.personalbudget;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import com.example.personalbudget.entity.Budget;
import com.example.personalbudget.viewmodel.BudgetViewModel;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Activity for budget management
 * Implements FR3.1 and FR3.2 from SRS: Set monthly budget and overspending alerts
 */
public class BudgetActivity extends AppCompatActivity {
    
    private EditText budgetAmountEditText;
    private TextView currentMonthText;
    private TextView currentBudgetText;
    private TextView spentAmountText;
    private TextView remainingAmountText;
    private Button saveBudgetButton;
    
    private BudgetViewModel budgetViewModel;
    private String currentMonth;
    private int currentYear;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);
        
        initializeViews();
        setupCurrentMonth();
        setupViewModel();
        setupClickListeners();
        observeData();
    }
    
    private void initializeViews() {
        budgetAmountEditText = findViewById(R.id.budgetAmountEditText);
        currentMonthText = findViewById(R.id.currentMonthText);
        currentBudgetText = findViewById(R.id.currentBudgetText);
        spentAmountText = findViewById(R.id.spentAmountText);
        remainingAmountText = findViewById(R.id.remainingAmountText);
        saveBudgetButton = findViewById(R.id.saveBudgetButton);
    }
    
    private void setupCurrentMonth() {
        Calendar calendar = Calendar.getInstance();
        String[] monthNames = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};
        
        currentMonth = monthNames[calendar.get(Calendar.MONTH)];
        currentYear = calendar.get(Calendar.YEAR);
        
        currentMonthText.setText(currentMonth + " " + currentYear);
    }
    
    private void setupViewModel() {
        budgetViewModel = new ViewModelProvider(this).get(BudgetViewModel.class);
    }
    
    private void setupClickListeners() {
        saveBudgetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBudget();
            }
        });
    }
    
    private void observeData() {
        // Observe current budget
        budgetViewModel.getCurrentBudget().observe(this, new Observer<Budget>() {
            @Override
            public void onChanged(Budget budget) {
                if (budget != null) {
                    currentBudgetText.setText(formatCurrency(budget.getLimit()));
                    budgetAmountEditText.setText(String.valueOf(budget.getLimit()));
                } else {
                    currentBudgetText.setText(formatCurrency(0.0));
                }
            }
        });
        
        // Observe spent amount
        budgetViewModel.getSpentAmount().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double spent) {
                if (spent != null) {
                    spentAmountText.setText(formatCurrency(spent));
                } else {
                    spentAmountText.setText(formatCurrency(0.0));
                }
            }
        });
        
        // Observe remaining amount
        budgetViewModel.getRemainingAmount().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double remaining) {
                if (remaining != null) {
                    remainingAmountText.setText(formatCurrency(remaining));
                    
                    // Set color based on remaining amount
                    if (remaining < 0) {
                        remainingAmountText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                        // Show overspending alert
                        showOverspendingAlert();
                    } else {
                        remainingAmountText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    }
                } else {
                    remainingAmountText.setText(formatCurrency(0.0));
                }
            }
        });
    }
    
    private void saveBudget() {
        String amountText = budgetAmountEditText.getText().toString().trim();
        if (amountText.isEmpty()) {
            budgetAmountEditText.setError("Budget amount is required");
            return;
        }
        
        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                budgetAmountEditText.setError("Budget amount must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            budgetAmountEditText.setError("Invalid amount format");
            return;
        }
        
        Budget budget = new Budget(currentMonth, currentYear, amount);
        budgetViewModel.saveBudget(budget);
        
        Toast.makeText(this, "Budget saved successfully", Toast.LENGTH_SHORT).show();
    }
    
    private void showOverspendingAlert() {
        Toast.makeText(this, "Warning: You have exceeded your monthly budget!", 
            Toast.LENGTH_LONG).show();
    }
    
    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
        return "Tsh " + formatter.format(amount);
    }
}
