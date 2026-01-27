package com.example.personalbudget.dao;

import androidx.room.*;
import androidx.lifecycle.LiveData;
import com.example.personalbudget.entity.MonthlySummary;
import java.util.List;

/**
 * Data Access Object for Monthly Summary operations
 * Handles monthly financial data aggregation and retrieval
 */
@Dao
public interface MonthlySummaryDao {
    
    // Create
    @Insert
    long insertMonthlySummary(MonthlySummary monthlySummary);
    
    @Insert
    void insertMonthlySummaries(List<MonthlySummary> monthlySummaries);
    
    // Read
    @Query("SELECT * FROM monthly_summaries ORDER BY year DESC, month DESC")
    LiveData<List<MonthlySummary>> getAllMonthlySummaries();
    
    @Query("SELECT * FROM monthly_summaries WHERE id = :id")
    LiveData<MonthlySummary> getMonthlySummaryById(int id);
    
    @Query("SELECT * FROM monthly_summaries WHERE year = :year ORDER BY month ASC")
    LiveData<List<MonthlySummary>> getMonthlySummariesByYear(int year);
    
    @Query("SELECT * FROM monthly_summaries WHERE year = :year AND month = :month")
    LiveData<MonthlySummary> getMonthlySummaryByYearAndMonth(int year, int month);
    
    @Query("SELECT * FROM monthly_summaries WHERE year = :year AND month = :month")
    MonthlySummary getMonthlySummaryByYearAndMonthSync(int year, int month);
    
    // Update
    @Update
    void updateMonthlySummary(MonthlySummary monthlySummary);
    
    @Query("UPDATE monthly_summaries SET total_income = :income, total_expenses = :expenses, " +
           "balance = :balance, budget_remaining = :budgetRemaining, transaction_count = :count, " +
           "updated_at = :timestamp WHERE year = :year AND month = :month")
    void updateMonthlySummaryData(int year, int month, double income, double expenses, 
                                 double balance, double budgetRemaining, int count, long timestamp);
    
    // Delete
    @Delete
    void deleteMonthlySummary(MonthlySummary monthlySummary);
    
    @Query("DELETE FROM monthly_summaries WHERE id = :id")
    void deleteMonthlySummaryById(int id);
    
    @Query("DELETE FROM monthly_summaries WHERE year = :year")
    void deleteMonthlySummariesByYear(int year);
    
    @Query("DELETE FROM monthly_summaries")
    void deleteAllMonthlySummaries();
    
    // Aggregation queries
    @Query("SELECT SUM(total_income) FROM monthly_summaries WHERE year = :year")
    LiveData<Double> getTotalIncomeForYear(int year);
    
    @Query("SELECT SUM(total_expenses) FROM monthly_summaries WHERE year = :year")
    LiveData<Double> getTotalExpensesForYear(int year);
    
    @Query("SELECT AVG(total_income) FROM monthly_summaries WHERE year = :year")
    LiveData<Double> getAverageIncomeForYear(int year);
    
    @Query("SELECT AVG(total_expenses) FROM monthly_summaries WHERE year = :year")
    LiveData<Double> getAverageExpensesForYear(int year);
    
    @Query("SELECT COUNT(*) FROM monthly_summaries WHERE year = :year")
    LiveData<Integer> getMonthCountForYear(int year);
    
    // Yearly statistics
    @Query("SELECT year, SUM(total_income) as totalIncome, SUM(total_expenses) as totalExpenses, " +
           "AVG(total_income) as avgIncome, AVG(total_expenses) as avgExpenses, " +
           "COUNT(*) as monthCount FROM monthly_summaries GROUP BY year ORDER BY year DESC")
    LiveData<List<YearlyStats>> getYearlyStatistics();
    
    // Helper class for yearly statistics
    class YearlyStats {
        public int year;
        public double totalIncome;
        public double totalExpenses;
        public double avgIncome;
        public double avgExpenses;
        public int monthCount;
        
        public YearlyStats(int year, double totalIncome, double totalExpenses, 
                          double avgIncome, double avgExpenses, int monthCount) {
            this.year = year;
            this.totalIncome = totalIncome;
            this.totalExpenses = totalExpenses;
            this.avgIncome = avgIncome;
            this.avgExpenses = avgExpenses;
            this.monthCount = monthCount;
        }
    }
}






