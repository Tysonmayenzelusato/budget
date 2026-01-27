package com.example.personalbudget.dao;

import androidx.room.*;
import androidx.lifecycle.LiveData;
import com.example.personalbudget.entity.Transaction;
import java.util.List;

/**
 * Data Access Object for Transaction operations
 * Implements CRUD operations as specified in SRS
 */
@Dao
public interface TransactionDao {
    
    // Create
    @Insert
    long insertTransaction(Transaction transaction);
    
    @Insert
    void insertTransactions(List<Transaction> transactions);
    
    // Read
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    LiveData<List<Transaction>> getAllTransactions();
    
    @Query("SELECT * FROM transactions WHERE id = :id")
    LiveData<Transaction> getTransactionById(int id);
    
    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY date DESC")
    LiveData<List<Transaction>> getTransactionsByType(String type);
    
    @Query("SELECT * FROM transactions WHERE category = :category ORDER BY date DESC")
    LiveData<List<Transaction>> getTransactionsByCategory(String category);
    
    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    LiveData<List<Transaction>> getTransactionsByDateRange(long startDate, long endDate);
    
    @Query("SELECT * FROM transactions WHERE note LIKE '%' || :searchQuery || '%' ORDER BY date DESC")
    LiveData<List<Transaction>> searchTransactionsByNote(String searchQuery);
    
    @Query("SELECT * FROM transactions WHERE (note LIKE '%' || :searchQuery || '%' OR category LIKE '%' || :searchQuery || '%') ORDER BY date DESC")
    LiveData<List<Transaction>> searchTransactions(String searchQuery);
    
    // Update
    @Update
    void updateTransaction(Transaction transaction);
    
    // Delete
    @Delete
    void deleteTransaction(Transaction transaction);
    
    @Query("DELETE FROM transactions WHERE id = :id")
    void deleteTransactionById(int id);
    
    @Query("DELETE FROM transactions")
    void deleteAllTransactions();
    
    // Aggregation queries for dashboard and reporting
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Income'")
    LiveData<Double> getTotalIncome();
    
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Expense'")
    LiveData<Double> getTotalExpenses();
    
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Income' AND date BETWEEN :startDate AND :endDate")
    LiveData<Double> getTotalIncomeByDateRange(long startDate, long endDate);
    
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Expense' AND date BETWEEN :startDate AND :endDate")
    LiveData<Double> getTotalExpensesByDateRange(long startDate, long endDate);
    
    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = 'Expense' AND date BETWEEN :startDate AND :endDate GROUP BY category ORDER BY total DESC")
    LiveData<List<CategorySummary>> getExpensesByCategory(long startDate, long endDate);
    
    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = 'Income' AND date BETWEEN :startDate AND :endDate GROUP BY category ORDER BY total DESC")
    LiveData<List<CategorySummary>> getIncomeByCategory(long startDate, long endDate);
    
    // Monthly summaries
    @Query("SELECT strftime('%Y-%m', date/1000, 'unixepoch') as month, " +
           "SUM(CASE WHEN type = 'Income' THEN amount ELSE 0 END) as income, " +
           "SUM(CASE WHEN type = 'Expense' THEN amount ELSE 0 END) as expense " +
           "FROM transactions GROUP BY month ORDER BY month DESC")
    LiveData<List<MonthlySummary>> getMonthlySummaries();
    
    // Helper class for category summaries
    class CategorySummary {
        public String category;
        public double total;
        
        public CategorySummary(String category, double total) {
            this.category = category;
            this.total = total;
        }
    }
    
    // Helper class for monthly summaries
    class MonthlySummary {
        public String month;
        public double income;
        public double expense;
        
        public MonthlySummary(String month, double income, double expense) {
            this.month = month;
            this.income = income;
            this.expense = expense;
        }
    }
}

