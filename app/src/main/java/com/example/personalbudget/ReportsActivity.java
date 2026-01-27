package com.example.personalbudget;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import com.example.personalbudget.viewmodel.ReportsViewModel;
import com.example.personalbudget.dao.TransactionDao;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Activity for reports and analytics
 * Implements FR4.1, FR4.2, FR4.3 from SRS: Monthly summaries, category charts, and filtering
 */
public class ReportsActivity extends AppCompatActivity {
    
    private PieChart categoryChart;
    private TextView monthlyIncomeText;
    private TextView monthlyExpenseText;
    private TextView monthlyBalanceText;
    private Button refreshButton;
    
    private ReportsViewModel reportsViewModel;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        
        initializeViews();
        setupViewModel();
        setupClickListeners();
        observeData();
        loadReports();
    }
    
    private void initializeViews() {
        categoryChart = findViewById(R.id.categoryChart);
        monthlyIncomeText = findViewById(R.id.monthlyIncomeText);
        monthlyExpenseText = findViewById(R.id.monthlyExpenseText);
        monthlyBalanceText = findViewById(R.id.monthlyBalanceText);
        refreshButton = findViewById(R.id.refreshButton);
    }
    
    private void setupViewModel() {
        reportsViewModel = new ViewModelProvider(this).get(ReportsViewModel.class);
    }
    
    private void setupClickListeners() {
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadReports();
            }
        });
    }
    
    private void observeData() {
        // Observe monthly income
        reportsViewModel.getMonthlyIncome().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double income) {
                if (income != null) {
                    monthlyIncomeText.setText(formatCurrency(income));
                } else {
                    monthlyIncomeText.setText(formatCurrency(0.0));
                }
            }
        });
        
        // Observe monthly expenses
        reportsViewModel.getMonthlyExpenses().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double expenses) {
                if (expenses != null) {
                    monthlyExpenseText.setText(formatCurrency(expenses));
                } else {
                    monthlyExpenseText.setText(formatCurrency(0.0));
                }
            }
        });
        
        // Observe monthly balance
        reportsViewModel.getMonthlyBalance().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double balance) {
                if (balance != null) {
                    monthlyBalanceText.setText(formatCurrency(balance));
                    // Set color based on balance
                    if (balance >= 0) {
                        monthlyBalanceText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    } else {
                        monthlyBalanceText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }
                } else {
                    monthlyBalanceText.setText(formatCurrency(0.0));
                }
            }
        });
        
        // Observe category data for chart
        reportsViewModel.getCategoryData().observe(this, new Observer<List<TransactionDao.CategorySummary>>() {
            @Override
            public void onChanged(List<TransactionDao.CategorySummary> categoryData) {
                if (categoryData != null && !categoryData.isEmpty()) {
                    updateCategoryChart(categoryData);
                }
            }
        });
    }
    
    private void loadReports() {
        reportsViewModel.loadCurrentMonthData();
    }
    
    private void updateCategoryChart(List<TransactionDao.CategorySummary> categoryData) {
        List<PieEntry> entries = new ArrayList<>();
        
        for (TransactionDao.CategorySummary category : categoryData) {
            entries.add(new PieEntry((float) category.total, category.category));
        }
        
        PieDataSet dataSet = new PieDataSet(entries, "Expenses by Category");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        
        PieData data = new PieData(dataSet);
        data.setValueFormatter(new com.github.mikephil.charting.formatter.PercentFormatter());
        
        categoryChart.setData(data);
        categoryChart.setDescription(null);
        categoryChart.setCenterText("Expenses");
        categoryChart.setCenterTextSize(16f);
        categoryChart.animateY(1000);
        categoryChart.invalidate();
    }
    
    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
        return "Tsh " + formatter.format(amount);
    }
}
