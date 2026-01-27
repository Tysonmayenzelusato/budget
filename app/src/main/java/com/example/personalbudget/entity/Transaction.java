package com.example.personalbudget.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import java.util.Date;

/**
 * Transaction entity representing income and expense records
 * Based on SRS requirements: id, type, category, amount, date, note
 */
@Entity(tableName = "transactions")
public class Transaction {
    
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    @ColumnInfo(name = "type")
    private String type; // "Income" or "Expense"
    
    @ColumnInfo(name = "category")
    private String category; // Food, Transport, Salary, Utilities, etc.
    
    @ColumnInfo(name = "amount")
    private double amount;
    
    @ColumnInfo(name = "date")
    private long date; // Stored as timestamp
    
    @ColumnInfo(name = "note")
    private String note;
    
    @ColumnInfo(name = "created_at")
    private long createdAt; // When the record was created
    
    // Default constructor
    public Transaction() {
        this.createdAt = System.currentTimeMillis();
    }
    
    // Constructor with parameters
    @androidx.room.Ignore
    public Transaction(String type, String category, double amount, long date, String note) {
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.note = note;
        this.createdAt = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public long getDate() {
        return date;
    }
    
    public void setDate(long date) {
        this.date = date;
    }
    
    public String getNote() {
        return note;
    }
    
    public void setNote(String note) {
        this.note = note;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    // Helper methods
    public boolean isIncome() {
        return "Income".equals(type);
    }
    
    public boolean isExpense() {
        return "Expense".equals(type);
    }
    
    public Date getDateAsDate() {
        return new Date(date);
    }
    
    public void setDateFromDate(Date date) {
        this.date = date.getTime();
    }
    
    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", category='" + category + '\'' +
                ", amount=" + amount +
                ", date=" + date +
                ", note='" + note + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
