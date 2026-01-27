package com.example.personalbudget.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.personalbudget.repository.TransactionRepository;

/**
 * ViewModel for Dashboard functionality
 * Manages financial summary data and calculations
 */
public class DashboardViewModel extends AndroidViewModel {
    
    private TransactionRepository transactionRepository;
    private MediatorLiveData<Double> balance;
    
    public DashboardViewModel(Application application) {
        super(application);
        transactionRepository = new TransactionRepository(application);
        balance = new MediatorLiveData<>();
        
        // Calculate balance by combining income and expenses
        balance.addSource(transactionRepository.getTotalIncome(), income -> {
            Double expenses = transactionRepository.getTotalExpenses().getValue();
            if (income != null && expenses != null) {
                balance.setValue(income - expenses);
            } else if (income != null) {
                balance.setValue(income);
            } else if (expenses != null) {
                balance.setValue(-expenses);
            } else {
                balance.setValue(0.0);
            }
        });
        
        balance.addSource(transactionRepository.getTotalExpenses(), expenses -> {
            Double income = transactionRepository.getTotalIncome().getValue();
            if (income != null && expenses != null) {
                balance.setValue(income - expenses);
            } else if (income != null) {
                balance.setValue(income);
            } else if (expenses != null) {
                balance.setValue(-expenses);
            } else {
                balance.setValue(0.0);
            }
        });
    }
    
    public LiveData<Double> getTotalIncome() {
        return transactionRepository.getTotalIncome();
    }
    
    public LiveData<Double> getTotalExpenses() {
        return transactionRepository.getTotalExpenses();
    }
    
    public LiveData<Double> getBalance() {
        return balance;
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        transactionRepository.shutdown();
    }
}
