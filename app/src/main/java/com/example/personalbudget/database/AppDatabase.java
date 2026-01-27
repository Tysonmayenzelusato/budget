package com.example.personalbudget.database;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import android.content.Context;
import com.example.personalbudget.dao.TransactionDao;
import com.example.personalbudget.dao.BudgetDao;
import com.example.personalbudget.dao.MonthlySummaryDao;
import com.example.personalbudget.entity.Transaction;
import com.example.personalbudget.entity.Budget;
import com.example.personalbudget.entity.MonthlySummary;

/**
 * Room database class for Personal Budget App
 * Based on SRS requirements for SQLite/Room storage
 */
@Database(
    entities = {Transaction.class, Budget.class, MonthlySummary.class},
    version = 2,
    exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    
    public abstract TransactionDao transactionDao();
    public abstract BudgetDao budgetDao();
    public abstract MonthlySummaryDao monthlySummaryDao();
    
    private static volatile AppDatabase INSTANCE;
    
    /**
     * Get database instance using Singleton pattern
     * @param context Application context
     * @return AppDatabase instance
     */
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "personal_budget_database"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * Close database connection
     */
    public static void closeDatabase() {
        if (INSTANCE != null && INSTANCE.isOpen()) {
            INSTANCE.close();
            INSTANCE = null;
        }
    }
}
