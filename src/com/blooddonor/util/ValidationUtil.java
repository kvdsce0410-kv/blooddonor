package com.blooddonor.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Input validation and date parsing/formatting helpers.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern MOBILE_PATTERN =
            Pattern.compile("^[0-9+\\-\\s]{10,15}$");
    private static final Pattern PIN_PATTERN =
            Pattern.compile("^[0-9]{5,6}$");

    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter NUMERIC_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter ISO_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    public static final String[] BLOOD_GROUPS = {
        "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    };

    private ValidationUtil() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidMobile(String mobile) {
        if (mobile == null) {
            return false;
        }
        String digitsOnly = mobile.replaceAll("[^0-9]", "");
        return MOBILE_PATTERN.matcher(mobile.trim()).matches() && digitsOnly.length() >= 10;
    }

    public static boolean isValidPinCode(String pin) {
        return pin != null && PIN_PATTERN.matcher(pin.trim()).matches();
    }

    public static LocalDate parseFlexibleDate(String input) {
        if (isBlank(input)) {
            return null;
        }
        String trimmed = input.trim();
        DateTimeFormatter[] formatters = {ISO_FMT, NUMERIC_FMT, DISPLAY_FMT, DateTimeFormatter.ofPattern("yyyy/MM/dd"), DateTimeFormatter.ofPattern("dd/MM/yyyy")};
        for (DateTimeFormatter fmt : formatters) {
            try {
                return LocalDate.parse(trimmed, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    public static String formatDisplayDate(LocalDate date) {
        return date == null ? "Not Set" : DISPLAY_FMT.format(date);
    }

    public static String formatNumericDate(LocalDate date) {
        return date == null ? "-" : NUMERIC_FMT.format(date);
    }
}
