package com.example.personalbudget.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

/**
 * Budget entity for monthly budget management
 * Based on SRS requirements: id, month, year, limit
 */
@Entity(tableName = "budgets")
public class Budget {
    
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    @ColumnInfo(name = "month")
    private String month; // Month name or number
    
    @ColumnInfo(name = "year")
    private int year;
    
    @ColumnInfo(name = "limit")
    private double limit; // Budget limit amount
    
    @ColumnInfo(name = "created_at")
    private long createdAt; // When the budget was created
    
    @ColumnInfo(name = "updated_at")
    private long updatedAt; // When the budget was last updated
    
    // Default constructor
    public Budget() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
    
    // Constructor with parameters
    @androidx.room.Ignore
    public Budget(String month, int year, double limit) {
        this.month = month;
        this.year = year;
        this.limit = limit;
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
    
    public String getMonth() {
        return month;
    }
    
    public void setMonth(String month) {
        this.month = month;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    public double getLimit() {
        return limit;
    }
    
    public void setLimit(double limit) {
        this.limit = limit;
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
    public String getMonthYearString() {
        return month + " " + year;
    }
    
    public void updateTimestamp() {
        this.updatedAt = System.currentTimeMillis();
    }
    
    @Override
    public String toString() {
        return "Budget{" +
                "id=" + id +
                ", month='" + month + '\'' +
                ", year=" + year +
                ", limit=" + limit +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
