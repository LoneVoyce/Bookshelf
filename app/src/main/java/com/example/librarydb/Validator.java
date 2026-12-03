package com.example.librarydb;

import java.util.Calendar;

/** Input rules: no empty fields; year must be between 1000 and the current year. */
public class Validator {

    public static final int MIN_YEAR = 1000;

    public static int currentYear() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    /** Returns an error message, or null if the input is valid. */
    public static String validate(String title, String author, String yearText) {
        if (title.trim().isEmpty() || author.trim().isEmpty() || yearText.trim().isEmpty()) {
            return "All fields are required";
        }
        int year;
        try {
            year = Integer.parseInt(yearText.trim());
        } catch (NumberFormatException e) {
            return "Year must be a number";
        }
        if (year < MIN_YEAR || year > currentYear()) {
            return "Year must be between " + MIN_YEAR + " and " + currentYear();
        }
        return null;
    }
}