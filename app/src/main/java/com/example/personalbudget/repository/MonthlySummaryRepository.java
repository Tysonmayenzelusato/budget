package com.example.personalbudget.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.personalbudget.database.AppDatabase;
import com.example.personalbudget.dao.MonthlySummaryDao;
import com.example.personalbudget.entity.MonthlySummary;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository class for Monthly Summary data management
 * Handles monthly financial data aggregation and storage
 */
public class MonthlySummaryRepository {
    
    private MonthlySummaryDao monthlySummaryDao;
    private ExecutorService executor;
    
    public MonthlySummaryRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        monthlySummaryDao = db.monthlySummaryDao();
        executor = Executors.newFixedThreadPool(2);
    }
    
    // Monthly Summary CRUD operations
    public void insertMonthlySummary(MonthlySummary monthlySummary) {
        executor.execute(() -> monthlySummaryDao.insertMonthlySummary(monthlySummary));
    }
    
    public void updateMonthlySummary(MonthlySummary monthlySummary) {
        executor.execute(() -> monthlySummaryDao.updateMonthlySummary(monthlySummary));
    }
    
    public void deleteMonthlySummary(MonthlySummary monthlySummary) {
        executor.execute(() -> monthlySummaryDao.deleteMonthlySummary(monthlySummary));
    }
    
    // LiveData queries
    public LiveData<List<MonthlySummary>> getAllMonthlySummaries() {
        return monthlySummaryDao.getAllMonthlySummaries();
    }
    
    public LiveData<MonthlySummary> getMonthlySummaryById(int id) {
        return monthlySummaryDao.getMonthlySummaryById(id);
    }
    
    public LiveData<List<MonthlySummary>> getMonthlySummariesByYear(int year) {
        return monthlySummaryDao.getMonthlySummariesByYear(year);
    }
    
    public LiveData<MonthlySummary> getMonthlySummaryByYearAndMonth(int year, int month) {
        return monthlySummaryDao.getMonthlySummaryByYearAndMonth(year, month);
    }
    
    // Yearly statistics
    public LiveData<Double> getTotalIncomeForYear(int year) {
        return monthlySummaryDao.getTotalIncomeForYear(year);
    }
    
    public LiveData<Double> getTotalExpensesForYear(int year) {
        return monthlySummaryDao.getTotalExpensesForYear(year);
    }
    
    public LiveData<Double> getAverageIncomeForYear(int year) {
        return monthlySummaryDao.getAverageIncomeForYear(year);
    }
    
    public LiveData<Double> getAverageExpensesForYear(int year) {
        return monthlySummaryDao.getAverageExpensesForYear(year);
    }
    
    public LiveData<List<MonthlySummaryDao.YearlyStats>> getYearlyStatistics() {
        return monthlySummaryDao.getYearlyStatistics();
    }
    
    // Helper methods
    public void updateOrCreateMonthlySummary(int year, int month, double income, 
                                           double expenses, double budgetLimit, int transactionCount) {
        executor.execute(() -> {
            MonthlySummary existing = monthlySummaryDao.getMonthlySummaryByYearAndMonthSync(year, month);
            if (existing != null) {
                // Update existing
                monthlySummaryDao.updateMonthlySummaryData(year, month, income, expenses, 
                    income - expenses, budgetLimit - expenses, transactionCount, System.currentTimeMillis());
            } else {
                // Create new
                String[] monthNames = {"January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"};
                MonthlySummary newSummary = new MonthlySummary(year, month, monthNames[month - 1], 
                    income, expenses, budgetLimit);
                newSummary.setTransactionCount(transactionCount);
                monthlySummaryDao.insertMonthlySummary(newSummary);
            }
        });
    }
    
    public void generateCurrentMonthSummary() {
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH) + 1; // Calendar months are 0-based
        
        // This would typically be called from a service or when transactions are added
        // For now, we'll create a placeholder that can be updated
        executor.execute(() -> {
            MonthlySummary existing = monthlySummaryDao.getMonthlySummaryByYearAndMonthSync(currentYear, currentMonth);
            if (existing == null) {
                String[] monthNames = {"January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"};
                MonthlySummary newSummary = new MonthlySummary(currentYear, currentMonth, 
                    monthNames[currentMonth - 1], 0.0, 0.0, 0.0);
                monthlySummaryDao.insertMonthlySummary(newSummary);
            }
        });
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






