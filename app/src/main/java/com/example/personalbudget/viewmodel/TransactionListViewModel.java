package com.example.personalbudget.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.personalbudget.entity.Transaction;
import com.example.personalbudget.repository.TransactionRepository;
import java.util.List;

/**
 * ViewModel for Transaction List functionality
 * Manages transaction data and search operations
 */
public class TransactionListViewModel extends AndroidViewModel {
    
    private TransactionRepository transactionRepository;
    private MutableLiveData<List<Transaction>> transactions;
    
    public TransactionListViewModel(Application application) {
        super(application);
        transactionRepository = new TransactionRepository(application);
        transactions = new MutableLiveData<>();
        
        // Load all transactions initially
        loadAllTransactions();
    }
    
    public LiveData<List<Transaction>> getTransactions() {
        return transactions;
    }
    
    public void loadAllTransactions() {
        transactionRepository.getAllTransactions().observeForever(transactionList -> {
            transactions.setValue(transactionList);
        });
    }
    
    public void searchTransactions(String query) {
        if (query == null || query.trim().isEmpty()) {
            loadAllTransactions();
        } else {
            transactionRepository.searchTransactions(query).observeForever(transactionList -> {
                transactions.setValue(transactionList);
            });
        }
    }
    
    public void filterByType(String type) {
        transactionRepository.getTransactionsByType(type).observeForever(transactionList -> {
            transactions.setValue(transactionList);
        });
    }
    
    public void filterByCategory(String category) {
        transactionRepository.getTransactionsByCategory(category).observeForever(transactionList -> {
            transactions.setValue(transactionList);
        });
    }
    
    public void filterByDateRange(long startDate, long endDate) {
        transactionRepository.getTransactionsByDateRange(startDate, endDate).observeForever(transactionList -> {
            transactions.setValue(transactionList);
        });
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        transactionRepository.shutdown();
    }
}






