package com.cse.sportsclub.service;

import com.cse.sportsclub.exception.ValidationException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.regex.Pattern;

/** Small collection of reusable input rules, each reporting a {@link ValidationException}. */
public final class Validators {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE =
            Pattern.compile("^[+]?[0-9\\s-]{7,15}$");

    private Validators() {
    }

    public static String requireText(String value, String field) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field, field + " cannot be empty.");
        }
        if (value.trim().length() > 60) {
            throw new ValidationException(field, field + " is too long (max 60 characters).");
        }
        return value.trim();
    }

    public static String requireEmail(String value) throws ValidationException {
        String email = requireText(value, "Email");
        if (!EMAIL.matcher(email).matches()) {
            throw new ValidationException("Email", "Enter a valid e-mail address, e.g. name@club.com.");
        }
        return email;
    }

    public static String requirePhone(String value) throws ValidationException {
        String phone = requireText(value, "Phone");
        if (!PHONE.matcher(phone).matches()) {
            throw new ValidationException("Phone", "Phone must contain 7 to 15 digits.");
        }
        return phone;
    }

    public static double requirePositive(double value, String field) throws ValidationException {
        if (Double.isNaN(value) || value <= 0) {
            throw new ValidationException(field, field + " must be greater than zero.");
        }
        if (value > 100_000) {
            throw new ValidationException(field, field + " looks unrealistic (max 100,000).");
        }
        return value;
    }

    public static int requireRange(int value, int min, int max, String field) throws ValidationException {
        if (value < min || value > max) {
            throw new ValidationException(field, field + " must be between " + min + " and " + max + ".");
        }
        return value;
    }

    public static LocalTime requireTimeRange(LocalTime start, LocalTime end) throws ValidationException {
        if (start == null || end == null) {
            throw new ValidationException("Time", "Start and end time are required.");
        }
        if (!start.isBefore(end)) {
            throw new ValidationException("Time", "The end time must be after the start time.");
        }
        return start;
    }

    public static LocalDate requireNotFuture(LocalDate date, String field) throws ValidationException {
        if (date == null) {
            throw new ValidationException(field, field + " is required.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException(field, field + " cannot be in the future.");
        }
        return date;
    }

    public static double parseAmount(String raw) throws ValidationException {
        try {
            return Double.parseDouble(raw.trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            throw new ValidationException("Amount", "Amount must be a number, e.g. 250.00");
        }
    }
}
