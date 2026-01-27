package com.example.personalbudget;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import com.example.personalbudget.viewmodel.DashboardViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DashboardViewModel dashboardViewModel;
    private TextView totalIncomeText;
    private TextView totalExpensesText;
    private TextView balanceText;
    private FloatingActionButton addTransactionFab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        setupViewModel();
        setupClickListeners();
        observeData();
    }

    private void initializeViews() {
        totalIncomeText = findViewById(R.id.totalIncomeText);
        totalExpensesText = findViewById(R.id.totalExpensesText);
        balanceText = findViewById(R.id.balanceText);
        addTransactionFab = findViewById(R.id.addTransactionFab);
    }

    private void setupViewModel() {
        dashboardViewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
    }

    private void setupClickListeners() {
        addTransactionFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);
                startActivity(intent);
            }
        });

        // Set up click listeners for other navigation buttons
        findViewById(R.id.viewTransactionsBtn).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TransactionListActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.budgetBtn).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BudgetActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.reportsBtn).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ReportsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.yearlyReportsBtn).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, YearlyReportsActivity.class);
            startActivity(intent);
        });
    }

    private void observeData() {
        // Observe total income
        dashboardViewModel.getTotalIncome().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double income) {
                if (income != null) {
                    totalIncomeText.setText(formatCurrency(income));
                } else {
                    totalIncomeText.setText(formatCurrency(0.0));
                }
            }
        });

        // Observe total expenses
        dashboardViewModel.getTotalExpenses().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double expenses) {
                if (expenses != null) {
                    totalExpensesText.setText(formatCurrency(expenses));
                } else {
                    totalExpensesText.setText(formatCurrency(0.0));
                }
            }
        });

        // Observe balance
        dashboardViewModel.getBalance().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double balance) {
                if (balance != null) {
                    balanceText.setText(formatCurrency(balance));
                    // Set color based on positive/negative balance
                    if (balance >= 0) {
                        balanceText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    } else {
                        balanceText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }
                } else {
                    balanceText.setText(formatCurrency(0.0));
                }
            }
        });
    }

    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
        return "Tsh " + formatter.format(amount);
    }
}