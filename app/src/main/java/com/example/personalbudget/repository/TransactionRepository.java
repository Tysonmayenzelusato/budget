package com.example.personalbudget.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.personalbudget.database.AppDatabase;
import com.example.personalbudget.dao.TransactionDao;
import com.example.personalbudget.entity.Transaction;
import com.example.personalbudget.service.MonthlySummaryService;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository class for Transaction data management
 * Implements repository pattern for clean architecture
 */
public class TransactionRepository {
    
    private TransactionDao transactionDao;
    private ExecutorService executor;
    private Application application;
    
    public TransactionRepository(Application application) {
        this.application = application;
        AppDatabase db = AppDatabase.getDatabase(application);
        transactionDao = db.transactionDao();
        executor = Executors.newFixedThreadPool(4);
    }
    
    // Transaction CRUD operations
    public void insertTransaction(Transaction transaction) {
        executor.execute(() -> {
            transactionDao.insertTransaction(transaction);
            // Update monthly summary for the transaction's month
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(transaction.getDate());
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH) + 1;
            MonthlySummaryService.getInstance(application).updateMonthlySummary(year, month);
        });
    }
    
    public void updateTransaction(Transaction transaction) {
        executor.execute(() -> {
            transactionDao.updateTransaction(transaction);
            // Update monthly summary for the transaction's month
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(transaction.getDate());
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH) + 1;
            MonthlySummaryService.getInstance(application).updateMonthlySummary(year, month);
        });
    }
    
    public void deleteTransaction(Transaction transaction) {
        executor.execute(() -> {
            transactionDao.deleteTransaction(transaction);
            // Update monthly summary for the transaction's month
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(transaction.getDate());
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH) + 1;
            MonthlySummaryService.getInstance(application).updateMonthlySummary(year, month);
        });
    }
    
    public void deleteTransactionById(int id) {
        executor.execute(() -> {
            // Get transaction before deleting to know which month to update
            Transaction transaction = transactionDao.getTransactionById(id).getValue();
            transactionDao.deleteTransactionById(id);
            if (transaction != null) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(transaction.getDate());
                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH) + 1;
                MonthlySummaryService.getInstance(application).updateMonthlySummary(year, month);
            }
        });
    }
    
    // LiveData queries
    public LiveData<List<Transaction>> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }
    
    public LiveData<Transaction> getTransactionById(int id) {
        return transactionDao.getTransactionById(id);
    }
    
    public LiveData<List<Transaction>> getTransactionsByType(String type) {
        return transactionDao.getTransactionsByType(type);
    }
    
    public LiveData<List<Transaction>> getTransactionsByCategory(String category) {
        return transactionDao.getTransactionsByCategory(category);
    }
    
    public LiveData<List<Transaction>> getTransactionsByDateRange(long startDate, long endDate) {
        return transactionDao.getTransactionsByDateRange(startDate, endDate);
    }
    
    public LiveData<List<Transaction>> searchTransactions(String searchQuery) {
        return transactionDao.searchTransactions(searchQuery);
    }
    
    // Dashboard and reporting queries
    public LiveData<Double> getTotalIncome() {
        return transactionDao.getTotalIncome();
    }
    
    public LiveData<Double> getTotalExpenses() {
        return transactionDao.getTotalExpenses();
    }
    
    public LiveData<Double> getTotalIncomeByDateRange(long startDate, long endDate) {
        return transactionDao.getTotalIncomeByDateRange(startDate, endDate);
    }
    
    public LiveData<Double> getTotalExpensesByDateRange(long startDate, long endDate) {
        return transactionDao.getTotalExpensesByDateRange(startDate, endDate);
    }
    
    public LiveData<List<TransactionDao.CategorySummary>> getExpensesByCategory(long startDate, long endDate) {
        return transactionDao.getExpensesByCategory(startDate, endDate);
    }
    
    public LiveData<List<TransactionDao.CategorySummary>> getIncomeByCategory(long startDate, long endDate) {
        return transactionDao.getIncomeByCategory(startDate, endDate);
    }
    
    public LiveData<List<TransactionDao.MonthlySummary>> getMonthlySummaries() {
        return transactionDao.getMonthlySummaries();
    }
    
    /**
     * Shutdown executor service
     */
    public void shutdown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
