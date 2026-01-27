package com.example.personalbudget.database;

import androidx.room.TypeConverter;
import java.util.Date;

/**
 * Type converters for Room database
 * Handles conversion between Java types and SQLite types
 */
public class Converters {
    
    /**
     * Convert timestamp to Date object
     * @param timestamp Long timestamp
     * @return Date object
     */
    @TypeConverter
    public static Date fromTimestamp(Long timestamp) {
        return timestamp == null ? null : new Date(timestamp);
    }
    
    /**
     * Convert Date object to timestamp
     * @param date Date object
     * @return Long timestamp
     */
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
}

