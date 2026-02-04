package com.tcs.ilp.loan.otpservice.util;

import java.util.regex.Pattern;

public final class IdentifierUtil {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Basic phone pattern: +<8-15 digits> or 10-15 digits
    private static final Pattern PHONE =
            Pattern.compile("^(\\+\\d{8,15}|\\d{10,15})$");

    private IdentifierUtil() {}

    public static boolean isEmail(String s) { return s != null && EMAIL.matcher(s).matches(); }
    public static boolean isPhone(String s) { return s != null && PHONE.matcher(s).matches(); }
    public static boolean isValidRecipient(String s) { return isEmail(s) || isPhone(s); }
}