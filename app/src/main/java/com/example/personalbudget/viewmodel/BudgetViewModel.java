package com.example.personalbudget.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.personalbudget.entity.Budget;
import com.example.personalbudget.repository.BudgetRepository;
import com.example.personalbudget.repository.TransactionRepository;
import java.util.Calendar;

/**
 * ViewModel for Budget functionality
 * Manages budget data and calculations
 */
public class BudgetViewModel extends AndroidViewModel {
    
    private BudgetRepository budgetRepository;
    private TransactionRepository transactionRepository;
    private MutableLiveData<Budget> currentBudget;
    private MutableLiveData<Double> spentAmount;
    private MediatorLiveData<Double> remainingAmount;
    
    private String currentMonth;
    private int currentYear;
    
    public BudgetViewModel(Application application) {
        super(application);
        budgetRepository = new BudgetRepository(application);
        transactionRepository = new TransactionRepository(application);
        
        // Get current month and year
        Calendar calendar = Calendar.getInstance();
        String[] monthNames = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};
        currentMonth = monthNames[calendar.get(Calendar.MONTH)];
        currentYear = calendar.get(Calendar.YEAR);
        
        currentBudget = new MutableLiveData<>();
        spentAmount = new MutableLiveData<>();
        remainingAmount = new MediatorLiveData<>();
        
        // Load current month budget
        loadCurrentBudget();
        
        // Calculate spent amount for current month
        calculateSpentAmount();
        
        // Calculate remaining amount
        remainingAmount.addSource(currentBudget, budget -> {
            Double spent = spentAmount.getValue();
            if (budget != null && spent != null) {
                remainingAmount.setValue(budget.getLimit() - spent);
            } else if (budget != null) {
                remainingAmount.setValue(budget.getLimit());
            } else {
                remainingAmount.setValue(0.0);
            }
        });
        
        remainingAmount.addSource(spentAmount, spent -> {
            Budget budget = currentBudget.getValue();
            if (budget != null && spent != null) {
                remainingAmount.setValue(budget.getLimit() - spent);
            } else if (budget != null) {
                remainingAmount.setValue(budget.getLimit());
            } else if (spent != null) {
                remainingAmount.setValue(-spent);
            } else {
                remainingAmount.setValue(0.0);
            }
        });
    }
    
    public LiveData<Budget> getCurrentBudget() {
        return currentBudget;
    }
    
    public LiveData<Double> getSpentAmount() {
        return spentAmount;
    }
    
    public LiveData<Double> getRemainingAmount() {
        return remainingAmount;
    }
    
    private void loadCurrentBudget() {
        budgetRepository.getCurrentMonthBudget(currentMonth, currentYear).observeForever(budget -> {
            currentBudget.setValue(budget);
        });
    }
    
    private void calculateSpentAmount() {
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
        
        // Get expenses for current month
        transactionRepository.getTotalExpensesByDateRange(startOfMonth, endOfMonth)
            .observeForever(expenses -> {
                spentAmount.setValue(expenses != null ? expenses : 0.0);
            });
    }
    
    public void saveBudget(Budget budget) {
        budgetRepository.insertBudget(budget);
        currentBudget.setValue(budget);
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        budgetRepository.shutdown();
        transactionRepository.shutdown();
    }
}
