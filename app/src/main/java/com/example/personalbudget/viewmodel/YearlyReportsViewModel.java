package com.example.personalbudget.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.personalbudget.entity.MonthlySummary;
import com.example.personalbudget.repository.MonthlySummaryRepository;
import java.util.List;

/**
 * ViewModel for Yearly Reports functionality
 * Manages yearly financial data and monthly breakdowns
 */
public class YearlyReportsViewModel extends AndroidViewModel {
    
    private MonthlySummaryRepository monthlySummaryRepository;
    private MutableLiveData<Double> yearlyIncome;
    private MutableLiveData<Double> yearlyExpenses;
    private MediatorLiveData<Double> yearlyBalance;
    private MutableLiveData<Double> averageIncome;
    private MutableLiveData<Double> averageExpenses;
    private MutableLiveData<List<MonthlySummary>> monthlySummaries;
    
    public YearlyReportsViewModel(Application application) {
        super(application);
        monthlySummaryRepository = new MonthlySummaryRepository(application);
        
        yearlyIncome = new MutableLiveData<>();
        yearlyExpenses = new MutableLiveData<>();
        yearlyBalance = new MediatorLiveData<>();
        averageIncome = new MutableLiveData<>();
        averageExpenses = new MutableLiveData<>();
        monthlySummaries = new MutableLiveData<>();
        
        // Calculate yearly balance
        yearlyBalance.addSource(yearlyIncome, income -> {
            Double expenses = yearlyExpenses.getValue();
            if (income != null && expenses != null) {
                yearlyBalance.setValue(income - expenses);
            } else if (income != null) {
                yearlyBalance.setValue(income);
            } else if (expenses != null) {
                yearlyBalance.setValue(-expenses);
            } else {
                yearlyBalance.setValue(0.0);
            }
        });
        
        yearlyBalance.addSource(yearlyExpenses, expenses -> {
            Double income = yearlyIncome.getValue();
            if (income != null && expenses != null) {
                yearlyBalance.setValue(income - expenses);
            } else if (income != null) {
                yearlyBalance.setValue(income);
            } else if (expenses != null) {
                yearlyBalance.setValue(-expenses);
            } else {
                yearlyBalance.setValue(0.0);
            }
        });
    }
    
    public LiveData<Double> getYearlyIncome() {
        return yearlyIncome;
    }
    
    public LiveData<Double> getYearlyExpenses() {
        return yearlyExpenses;
    }
    
    public LiveData<Double> getYearlyBalance() {
        return yearlyBalance;
    }
    
    public LiveData<Double> getAverageIncome() {
        return averageIncome;
    }
    
    public LiveData<Double> getAverageExpenses() {
        return averageExpenses;
    }
    
    public LiveData<List<MonthlySummary>> getMonthlySummaries() {
        return monthlySummaries;
    }
    
    public void loadYearlyData(int year) {
        // Load yearly income
        monthlySummaryRepository.getTotalIncomeForYear(year).observeForever(income -> {
            yearlyIncome.setValue(income != null ? income : 0.0);
        });
        
        // Load yearly expenses
        monthlySummaryRepository.getTotalExpensesForYear(year).observeForever(expenses -> {
            yearlyExpenses.setValue(expenses != null ? expenses : 0.0);
        });
        
        // Load average income
        monthlySummaryRepository.getAverageIncomeForYear(year).observeForever(avgIncome -> {
            averageIncome.setValue(avgIncome != null ? avgIncome : 0.0);
        });
        
        // Load average expenses
        monthlySummaryRepository.getAverageExpensesForYear(year).observeForever(avgExpenses -> {
            averageExpenses.setValue(avgExpenses != null ? avgExpenses : 0.0);
        });
        
        // Load monthly summaries
        monthlySummaryRepository.getMonthlySummariesByYear(year).observeForever(summaries -> {
            monthlySummaries.setValue(summaries);
        });
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        monthlySummaryRepository.shutdown();
    }
}






