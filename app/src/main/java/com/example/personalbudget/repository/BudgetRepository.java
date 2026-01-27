package com.example.personalbudget.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.personalbudget.database.AppDatabase;
import com.example.personalbudget.dao.BudgetDao;
import com.example.personalbudget.entity.Budget;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository class for Budget data management
 * Implements repository pattern for clean architecture
 */
public class BudgetRepository {
    
    private BudgetDao budgetDao;
    private ExecutorService executor;
    
    public BudgetRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        budgetDao = db.budgetDao();
        executor = Executors.newFixedThreadPool(2);
    }
    
    // Budget CRUD operations
    public void insertBudget(Budget budget) {
        executor.execute(() -> budgetDao.insertBudget(budget));
    }
    
    public void updateBudget(Budget budget) {
        executor.execute(() -> budgetDao.updateBudget(budget));
    }
    
    public void deleteBudget(Budget budget) {
        executor.execute(() -> budgetDao.deleteBudget(budget));
    }
    
    public void deleteBudgetById(int id) {
        executor.execute(() -> budgetDao.deleteBudgetById(id));
    }
    
    // LiveData queries
    public LiveData<List<Budget>> getAllBudgets() {
        return budgetDao.getAllBudgets();
    }
    
    public LiveData<Budget> getBudgetById(int id) {
        return budgetDao.getBudgetById(id);
    }
    
    public LiveData<Budget> getBudgetByMonthAndYear(String month, int year) {
        return budgetDao.getBudgetByMonthAndYear(month, year);
    }
    
    public LiveData<List<Budget>> getBudgetsByYear(int year) {
        return budgetDao.getBudgetsByYear(year);
    }
    
    public LiveData<Integer> getBudgetCountForMonth(String month, int year) {
        return budgetDao.getBudgetCountForMonth(month, year);
    }
    
    public LiveData<Budget> getCurrentMonthBudget(String month, int year) {
        return budgetDao.getCurrentMonthBudget(month, year);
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

