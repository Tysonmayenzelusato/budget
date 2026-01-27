package com.example.personalbudget.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

/**
 * Monthly Summary entity for tracking monthly financial data
 * Stores aggregated data for each month
 */
@Entity(tableName = "monthly_summaries")
public class MonthlySummary {
    
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    @ColumnInfo(name = "year")
    private int year;
    
    @ColumnInfo(name = "month")
    private int month; // 1-12
    
    @ColumnInfo(name = "month_name")
    private String monthName; // January, February, etc.
    
    @ColumnInfo(name = "total_income")
    private double totalIncome;
    
    @ColumnInfo(name = "total_expenses")
    private double totalExpenses;
    
    @ColumnInfo(name = "balance")
    private double balance;
    
    @ColumnInfo(name = "budget_limit")
    private double budgetLimit;
    
    @ColumnInfo(name = "budget_remaining")
    private double budgetRemaining;
    
    @ColumnInfo(name = "transaction_count")
    private int transactionCount;
    
    @ColumnInfo(name = "created_at")
    private long createdAt;
    
    @ColumnInfo(name = "updated_at")
    private long updatedAt;
    
    // Default constructor
    public MonthlySummary() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
    
    // Constructor with parameters
    @androidx.room.Ignore
    public MonthlySummary(int year, int month, String monthName, double totalIncome, 
                         double totalExpenses, double budgetLimit) {
        this.year = year;
        this.month = month;
        this.monthName = monthName;
        this.totalIncome = totalIncome;
        this.totalExpenses = totalExpenses;
        this.balance = totalIncome - totalExpenses;
        this.budgetLimit = budgetLimit;
        this.budgetRemaining = budgetLimit - totalExpenses;
        this.transactionCount = 0;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    public int getMonth() {
        return month;
    }
    
    public void setMonth(int month) {
        this.month = month;
    }
    
    public String getMonthName() {
        return monthName;
    }
    
    public void setMonthName(String monthName) {
        this.monthName = monthName;
    }
    
    public double getTotalIncome() {
        return totalIncome;
    }
    
    public void setTotalIncome(double totalIncome) {
        this.totalIncome = totalIncome;
        this.balance = this.totalIncome - this.totalExpenses;
    }
    
    public double getTotalExpenses() {
        return totalExpenses;
    }
    
    public void setTotalExpenses(double totalExpenses) {
        this.totalExpenses = totalExpenses;
        this.balance = this.totalIncome - this.totalExpenses;
        this.budgetRemaining = this.budgetLimit - totalExpenses;
    }
    
    public double getBalance() {
        return balance;
    }
    
    public void setBalance(double balance) {
        this.balance = balance;
    }
    
    public double getBudgetLimit() {
        return budgetLimit;
    }
    
    public void setBudgetLimit(double budgetLimit) {
        this.budgetLimit = budgetLimit;
        this.budgetRemaining = budgetLimit - this.totalExpenses;
    }
    
    public double getBudgetRemaining() {
        return budgetRemaining;
    }
    
    public void setBudgetRemaining(double budgetRemaining) {
        this.budgetRemaining = budgetRemaining;
    }
    
    public int getTransactionCount() {
        return transactionCount;
    }
    
    public void setTransactionCount(int transactionCount) {
        this.transactionCount = transactionCount;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public long getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Helper methods
    public String getYearMonthString() {
        return year + "-" + String.format("%02d", month);
    }
    
    public String getDisplayName() {
        return monthName + " " + year;
    }
    
    public void updateTimestamp() {
        this.updatedAt = System.currentTimeMillis();
    }
    
    public boolean isOverBudget() {
        return totalExpenses > budgetLimit;
    }
    
    public double getBudgetUtilization() {
        if (budgetLimit == 0) return 0;
        return (totalExpenses / budgetLimit) * 100;
    }
    
    @Override
    public String toString() {
        return "MonthlySummary{" +
                "id=" + id +
                ", year=" + year +
                ", month=" + month +
                ", monthName='" + monthName + '\'' +
                ", totalIncome=" + totalIncome +
                ", totalExpenses=" + totalExpenses +
                ", balance=" + balance +
                ", budgetLimit=" + budgetLimit +
                ", budgetRemaining=" + budgetRemaining +
                ", transactionCount=" + transactionCount +
                '}';
    }
}
