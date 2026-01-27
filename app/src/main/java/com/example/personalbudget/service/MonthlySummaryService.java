package com.example.personalbudget.service;

import android.app.Application;
import com.example.personalbudget.database.AppDatabase;
import com.example.personalbudget.dao.TransactionDao;
import com.example.personalbudget.dao.BudgetDao;
import com.example.personalbudget.dao.MonthlySummaryDao;
import com.example.personalbudget.entity.MonthlySummary;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service to automatically update monthly summaries
 * Ensures monthly data is always current when transactions are added/modified
 */
public class MonthlySummaryService {
    
    private static MonthlySummaryService instance;
    private Application application;
    private TransactionDao transactionDao;
    private BudgetDao budgetDao;
    private MonthlySummaryDao monthlySummaryDao;
    private ExecutorService executor;
    
    private MonthlySummaryService(Application application) {
        this.application = application;
        this.executor = Executors.newSingleThreadExecutor();
        AppDatabase db = AppDatabase.getDatabase(application);
        this.transactionDao = db.transactionDao();
        this.budgetDao = db.budgetDao();
        this.monthlySummaryDao = db.monthlySummaryDao();
    }
    
    public static synchronized MonthlySummaryService getInstance(Application application) {
        if (instance == null) {
            instance = new MonthlySummaryService(application);
        }
        return instance;
    }
    
    /**
     * Update monthly summary for a specific month
     * Called when transactions are added, updated, or deleted
     */
    public void updateMonthlySummary(int year, int month) {
        executor.execute(() -> {
            try {
                // Get start and end of the month
                Calendar calendar = Calendar.getInstance();
                calendar.set(year, month - 1, 1, 0, 0, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                long startOfMonth = calendar.getTimeInMillis();
                
                calendar.add(Calendar.MONTH, 1);
                long endOfMonth = calendar.getTimeInMillis();
                
                // Get income for the month
                Double income = transactionDao.getTotalIncomeByDateRange(startOfMonth, endOfMonth).getValue();
                if (income == null) income = 0.0;
                
                // Get expenses for the month
                Double expenses = transactionDao.getTotalExpensesByDateRange(startOfMonth, endOfMonth).getValue();
                if (expenses == null) expenses = 0.0;
                
                // Get budget for the month
                String[] monthNames = {"January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"};
                com.example.personalbudget.entity.Budget budget = budgetDao.getCurrentMonthBudget(monthNames[month - 1], year).getValue();
                double budgetLimit = budget != null ? budget.getLimit() : 0.0;
                
                // Count transactions for the month
                int transactionCount = 0;
                if (transactionDao.getAllTransactions().getValue() != null) {
                    transactionCount = (int) transactionDao.getAllTransactions().getValue().stream()
                        .filter(t -> t.getDate() >= startOfMonth && t.getDate() < endOfMonth)
                        .count();
                }
                
                // Create or update monthly summary
                MonthlySummary monthlySummary = new MonthlySummary(year, month, monthNames[month - 1], income, expenses, budgetLimit);
                monthlySummary.setTransactionCount(transactionCount);
                monthlySummaryDao.insertMonthlySummary(monthlySummary);
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    /**
     * Update current month summary
     */
    public void updateCurrentMonthSummary() {
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH) + 1; // Calendar months are 0-based
        
        updateMonthlySummary(currentYear, currentMonth);
    }
    
    /**
     * Update all monthly summaries for a year
     */
    public void updateYearlySummaries(int year) {
        for (int month = 1; month <= 12; month++) {
            updateMonthlySummary(year, month);
        }
    }
    
    /**
     * Shutdown the service
     */
    public void shutdown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
