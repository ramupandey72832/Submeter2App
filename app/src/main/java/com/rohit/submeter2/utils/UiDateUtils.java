package com.rohit.submeter2.utils;

import android.app.DatePickerDialog;
import android.content.Context;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class UiDateUtils {
    private static final SimpleDateFormat DISPLAY_FORMAT = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
    private static final SimpleDateFormat DB_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    // Regex patterns for validation
    private static final String DISPLAY_REGEX = "^\\d{2}-\\d{2}-\\d{4}$";
    private static final String DB_REGEX = "^\\d{4}-\\d{2}-\\d{2}$";

    public static String formatDateForDisplay(Calendar calendar) {
        if (calendar == null) return "";
        return DISPLAY_FORMAT.format(calendar.getTime());
    }

    public static String formatDateForDb(Calendar calendar) {
        if (calendar == null) return "";
        return DB_FORMAT.format(calendar.getTime());
    }

    public static void showDatePicker(Context context, Calendar calendar, DatePickerDialog.OnDateSetListener listener) {
        if (context == null || calendar == null) return;
        new DatePickerDialog(
                context,
                listener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    /**
     * Converts a date string in "dd-MM-yyyy" (or "yyyy-MM-dd") format to a Calendar instance safely using regex validation.
     *
     * @param dateStr The date string
     * @return Calendar instance set to the parsed date, or null if invalid/empty.
     */
    public static Calendar parseDateToCalendar(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }

        String trimmed = dateStr.trim();
        Calendar calendar = Calendar.getInstance();

        try {
            Date date;
            if (trimmed.matches(DISPLAY_REGEX)) {
                date = DISPLAY_FORMAT.parse(trimmed);
            } else if (trimmed.matches(DB_REGEX)) {
                date = DB_FORMAT.parse(trimmed);
            } else {
                // If it doesn't match either standard format pattern, return null safely
                return null;
            }

            if (date != null) {
                calendar.setTime(date);
                return calendar;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Converts a display date string ("dd-MM-yyyy") into the database storage format ("yyyy-MM-dd") safely.
     */
    public static String formatDateForDb(String displayDateStr) {
        if (displayDateStr == null || displayDateStr.trim().isEmpty()) {
            return "";
        }
        String trimmed = displayDateStr.trim();

        // If it's already in DB format, return it as-is
        if (trimmed.matches(DB_REGEX)) {
            return trimmed;
        }

        // If it matches display format, parse and convert
        if (trimmed.matches(DISPLAY_REGEX)) {
            try {
                Date date = DISPLAY_FORMAT.parse(trimmed);
                if (date != null) {
                    return DB_FORMAT.format(date);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        return trimmed; // Fallback
    }

    /**
     * Converts a database date string ("yyyy-MM-dd") into the UI display format ("dd-MM-yyyy") safely.
     */
    public static String formatDbDateForDisplay(String dbDateStr) {
        if (dbDateStr == null || dbDateStr.trim().isEmpty()) {
            return "";
        }
        String trimmed = dbDateStr.trim();

        // If it's already in display format, return it as-is
        if (trimmed.matches(DISPLAY_REGEX)) {
            return trimmed;
        }

        // If it matches DB format, parse and convert
        if (trimmed.matches(DB_REGEX)) {
            try {
                Date date = DB_FORMAT.parse(trimmed);
                if (date != null) {
                    return DISPLAY_FORMAT.format(date);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        return trimmed; // Fallback
    }

    public static String currentDate() {
        return DISPLAY_FORMAT.format(new Date());
    }
}