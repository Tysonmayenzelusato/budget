package com.example.personalbudget;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalbudget.adapter.MonthlySummaryAdapter;
import com.example.personalbudget.entity.MonthlySummary;
import com.example.personalbudget.viewmodel.YearlyReportsViewModel;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Activity for yearly reports and monthly breakdown
 * Shows detailed monthly data for the selected year
 */
public class YearlyReportsActivity extends AppCompatActivity {
    
    private Spinner yearSpinner;
    private TextView yearlyIncomeText;
    private TextView yearlyExpensesText;
    private TextView yearlyBalanceText;
    private TextView averageIncomeText;
    private TextView averageExpensesText;
    private BarChart monthlyChart;
    private RecyclerView monthlyRecyclerView;
    private Button exportButton;
    
    private YearlyReportsViewModel yearlyReportsViewModel;
    private MonthlySummaryAdapter monthlySummaryAdapter;
    private int selectedYear;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_yearly_reports);
        
        initializeViews();
        setupYearSpinner();
        setupRecyclerView();
        setupViewModel();
        setupClickListeners();
        observeData();
        
        // Set default year to current year
        selectedYear = Calendar.getInstance().get(Calendar.YEAR);
        yearSpinner.setSelection(getYearPosition(selectedYear));
        yearlyReportsViewModel.loadYearlyData(selectedYear);
    }
    
    private void initializeViews() {
        yearSpinner = findViewById(R.id.yearSpinner);
        yearlyIncomeText = findViewById(R.id.yearlyIncomeText);
        yearlyExpensesText = findViewById(R.id.yearlyExpensesText);
        yearlyBalanceText = findViewById(R.id.yearlyBalanceText);
        averageIncomeText = findViewById(R.id.averageIncomeText);
        averageExpensesText = findViewById(R.id.averageExpensesText);
        monthlyChart = findViewById(R.id.monthlyChart);
        monthlyRecyclerView = findViewById(R.id.monthlyRecyclerView);
        exportButton = findViewById(R.id.exportButton);
    }
    
    private void setupYearSpinner() {
        // Create list of years (current year and previous 5 years)
        List<Integer> years = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear; i >= currentYear - 5; i--) {
            years.add(i);
        }
        
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, years);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearSpinner.setAdapter(adapter);
    }
    
    private void setupRecyclerView() {
        monthlySummaryAdapter = new MonthlySummaryAdapter();
        monthlyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        monthlyRecyclerView.setAdapter(monthlySummaryAdapter);
    }
    
    private void setupViewModel() {
        yearlyReportsViewModel = new ViewModelProvider(this).get(YearlyReportsViewModel.class);
    }
    
    private void setupClickListeners() {
        yearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedYear = (Integer) parent.getItemAtPosition(position);
                yearlyReportsViewModel.loadYearlyData(selectedYear);
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
        
        exportButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO: Implement export functionality
                android.widget.Toast.makeText(YearlyReportsActivity.this, 
                    "Export functionality coming soon!", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void observeData() {
        // Observe yearly income
        yearlyReportsViewModel.getYearlyIncome().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double income) {
                yearlyIncomeText.setText(formatCurrency(income != null ? income : 0.0));
            }
        });
        
        // Observe yearly expenses
        yearlyReportsViewModel.getYearlyExpenses().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double expenses) {
                yearlyExpensesText.setText(formatCurrency(expenses != null ? expenses : 0.0));
            }
        });
        
        // Observe yearly balance
        yearlyReportsViewModel.getYearlyBalance().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double balance) {
                yearlyBalanceText.setText(formatCurrency(balance != null ? balance : 0.0));
                if (balance != null) {
                    if (balance >= 0) {
                        yearlyBalanceText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    } else {
                        yearlyBalanceText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }
                }
            }
        });
        
        // Observe average income
        yearlyReportsViewModel.getAverageIncome().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double avgIncome) {
                averageIncomeText.setText(formatCurrency(avgIncome != null ? avgIncome : 0.0));
            }
        });
        
        // Observe average expenses
        yearlyReportsViewModel.getAverageExpenses().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double avgExpenses) {
                averageExpensesText.setText(formatCurrency(avgExpenses != null ? avgExpenses : 0.0));
            }
        });
        
        // Observe monthly summaries
        yearlyReportsViewModel.getMonthlySummaries().observe(this, new Observer<List<MonthlySummary>>() {
            @Override
            public void onChanged(List<MonthlySummary> monthlySummaries) {
                monthlySummaryAdapter.setMonthlySummaries(monthlySummaries);
                updateMonthlyChart(monthlySummaries);
            }
        });
    }
    
    private void updateMonthlyChart(List<MonthlySummary> monthlySummaries) {
        if (monthlySummaries == null || monthlySummaries.isEmpty()) {
            return;
        }
        
        List<BarEntry> incomeEntries = new ArrayList<>();
        List<BarEntry> expenseEntries = new ArrayList<>();
        
        for (int i = 0; i < monthlySummaries.size(); i++) {
            MonthlySummary summary = monthlySummaries.get(i);
            incomeEntries.add(new BarEntry(i, (float) summary.getTotalIncome()));
            expenseEntries.add(new BarEntry(i, (float) summary.getTotalExpenses()));
        }
        
        BarDataSet incomeDataSet = new BarDataSet(incomeEntries, "Income");
        incomeDataSet.setColor(ColorTemplate.MATERIAL_COLORS[0]);
        
        BarDataSet expenseDataSet = new BarDataSet(expenseEntries, "Expenses");
        expenseDataSet.setColor(ColorTemplate.MATERIAL_COLORS[1]);
        
        BarData data = new BarData(incomeDataSet, expenseDataSet);
        data.setBarWidth(0.3f);
        
        monthlyChart.setData(data);
        monthlyChart.setDescription(null);
        monthlyChart.animateY(1000);
        monthlyChart.invalidate();
    }
    
    private int getYearPosition(int year) {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        return currentYear - year;
    }
    
    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
        return "Tsh " + formatter.format(amount);
    }
}
