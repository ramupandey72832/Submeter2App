package com.example.rrallutilitylib.util;



import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    private static final SimpleDateFormat DISPLAY_FORMAT = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
    private static final SimpleDateFormat DB_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public static String toDatabaseFormat(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return dateStr;
        }

        // If it's already in yyyy-MM-dd format, return it as-is immediately
        if (dateStr.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            return dateStr;
        }

        try {
            Date date = DISPLAY_FORMAT.parse(dateStr);
            return date != null ? DB_FORMAT.format(date) : dateStr;
        } catch (ParseException e) {
            return dateStr;
        }
    }

    public static String toDisplayFormat(String dbDateStr) {
        if (dbDateStr == null || dbDateStr.trim().isEmpty()) {
            return dbDateStr;
        }

        // If it's already in dd-MM-yyyy format, return it as-is
        if (dbDateStr.matches("^\\d{2}-\\d{2}-\\d{4}$")) {
            return dbDateStr;
        }

        try {
            Date date = DB_FORMAT.parse(dbDateStr);
            return date != null ? DISPLAY_FORMAT.format(date) : dbDateStr;
        } catch (ParseException e) {
            return dbDateStr;
        }
    }

    public static String formatDateForDb(Date date) {
        return DB_FORMAT.format(date);
    }
}