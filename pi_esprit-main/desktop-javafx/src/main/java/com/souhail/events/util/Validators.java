package com.souhail.events.util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

public final class Validators {

    private static final Pattern EMAIL =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validators() {}

    public static boolean isEmail(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }

    /** >= 8 chars, au moins 1 majuscule et 1 chiffre. */
    public static boolean isStrongPassword(String s) {
        if (s == null || s.length() < 8) return false;
        boolean upper = false, digit = false;
        for (char c : s.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isDigit(c)) digit = true;
        }
        return upper && digit;
    }

    public static boolean isNotBlank(String s) {
        return s != null && !s.isBlank();
    }

    public static boolean isPositiveInt(String s) {
        try { return Integer.parseInt(s.trim()) > 0; }
        catch (Exception e) { return false; }
    }

    public static boolean isNonNegativeDecimal(String s) {
        try { return new BigDecimal(s.trim()).signum() >= 0; }
        catch (Exception e) { return false; }
    }

    public static boolean isFutureDate(LocalDateTime d) {
        return d != null && d.isAfter(LocalDateTime.now());
    }
}
