package com.example.personalbudget.dao;

import androidx.room.*;
import androidx.lifecycle.LiveData;
import com.example.personalbudget.entity.Budget;
import java.util.List;

/**
 * Data Access Object for Budget operations
 * Implements CRUD operations for budget management
 */
@Dao
public interface BudgetDao {
    
    // Create
    @Insert
    long insertBudget(Budget budget);
    
    @Insert
    void insertBudgets(List<Budget> budgets);
    
    // Read
    @Query("SELECT * FROM budgets ORDER BY year DESC, month DESC")
    LiveData<List<Budget>> getAllBudgets();
    
    @Query("SELECT * FROM budgets WHERE id = :id")
    LiveData<Budget> getBudgetById(int id);
    
    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year")
    LiveData<Budget> getBudgetByMonthAndYear(String month, int year);
    
    @Query("SELECT * FROM budgets WHERE year = :year ORDER BY month DESC")
    LiveData<List<Budget>> getBudgetsByYear(int year);
    
    // Update
    @Update
    void updateBudget(Budget budget);
    
    // Delete
    @Delete
    void deleteBudget(Budget budget);
    
    @Query("DELETE FROM budgets WHERE id = :id")
    void deleteBudgetById(int id);
    
    @Query("DELETE FROM budgets")
    void deleteAllBudgets();
    
    // Check if budget exists for specific month/year
    @Query("SELECT COUNT(*) FROM budgets WHERE month = :month AND year = :year")
    LiveData<Integer> getBudgetCountForMonth(String month, int year);
    
    // Get current month budget
    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year LIMIT 1")
    LiveData<Budget> getCurrentMonthBudget(String month, int year);
}

