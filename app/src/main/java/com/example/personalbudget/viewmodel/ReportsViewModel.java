package com.example.personalbudget.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.personalbudget.dao.TransactionDao;
import com.example.personalbudget.repository.TransactionRepository;
import java.util.Calendar;
import java.util.List;

/**
 * ViewModel for Reports functionality
 * Manages reporting data and analytics
 */
public class ReportsViewModel extends AndroidViewModel {
    
    private TransactionRepository transactionRepository;
    private MutableLiveData<Double> monthlyIncome;
    private MutableLiveData<Double> monthlyExpenses;
    private MediatorLiveData<Double> monthlyBalance;
    private MutableLiveData<List<TransactionDao.CategorySummary>> categoryData;
    
    public ReportsViewModel(Application application) {
        super(application);
        transactionRepository = new TransactionRepository(application);
        
        monthlyIncome = new MutableLiveData<>();
        monthlyExpenses = new MutableLiveData<>();
        monthlyBalance = new MediatorLiveData<>();
        categoryData = new MutableLiveData<>();
        
        // Calculate balance by combining income and expenses
        monthlyBalance.addSource(monthlyIncome, income -> {
            Double expenses = monthlyExpenses.getValue();
            if (income != null && expenses != null) {
                monthlyBalance.setValue(income - expenses);
            } else if (income != null) {
                monthlyBalance.setValue(income);
            } else if (expenses != null) {
                monthlyBalance.setValue(-expenses);
            } else {
                monthlyBalance.setValue(0.0);
            }
        });
        
        monthlyBalance.addSource(monthlyExpenses, expenses -> {
            Double income = monthlyIncome.getValue();
            if (income != null && expenses != null) {
                monthlyBalance.setValue(income - expenses);
            } else if (income != null) {
                monthlyBalance.setValue(income);
            } else if (expenses != null) {
                monthlyBalance.setValue(-expenses);
            } else {
                monthlyBalance.setValue(0.0);
            }
        });
    }
    
    public LiveData<Double> getMonthlyIncome() {
        return monthlyIncome;
    }
    
    public LiveData<Double> getMonthlyExpenses() {
        return monthlyExpenses;
    }
    
    public LiveData<Double> getMonthlyBalance() {
        return monthlyBalance;
    }
    
    public LiveData<List<TransactionDao.CategorySummary>> getCategoryData() {
        return categoryData;
    }
    
    public void loadCurrentMonthData() {
        // Get start and end of current month
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startOfMonth = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endOfMonth = calendar.getTimeInMillis();
        
        // Load income for current month
        transactionRepository.getTotalIncomeByDateRange(startOfMonth, endOfMonth)
            .observeForever(income -> {
                monthlyIncome.setValue(income != null ? income : 0.0);
            });
        
        // Load expenses for current month
        transactionRepository.getTotalExpensesByDateRange(startOfMonth, endOfMonth)
            .observeForever(expenses -> {
                monthlyExpenses.setValue(expenses != null ? expenses : 0.0);
            });
        
        // Load category data for current month
        transactionRepository.getExpensesByCategory(startOfMonth, endOfMonth)
            .observeForever(categories -> {
                categoryData.setValue(categories);
            });
    }
    
    public void loadDataForDateRange(long startDate, long endDate) {
        // Load income for date range
        transactionRepository.getTotalIncomeByDateRange(startDate, endDate)
            .observeForever(income -> {
                monthlyIncome.setValue(income != null ? income : 0.0);
            });
        
        // Load expenses for date range
        transactionRepository.getTotalExpensesByDateRange(startDate, endDate)
            .observeForever(expenses -> {
                monthlyExpenses.setValue(expenses != null ? expenses : 0.0);
            });
        
        // Load category data for date range
        transactionRepository.getExpensesByCategory(startDate, endDate)
            .observeForever(categories -> {
                categoryData.setValue(categories);
            });
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        transactionRepository.shutdown();
    }
}
