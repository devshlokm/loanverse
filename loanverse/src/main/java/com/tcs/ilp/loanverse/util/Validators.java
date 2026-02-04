package com.tcs.ilp.loanverse.util;

import java.util.regex.Pattern;

public class Validators {
    public static final Pattern PAN = Pattern.compile("^[A-Z]{5}[0-9]{4}[A-Z]$");
    public static final Pattern AADHAAR = Pattern.compile("^[0-9]{12}$");
    public static final Pattern PHONE = Pattern.compile("^[0-9]{10}$");
    public static boolean isEmail(String s) { return s != null && s.contains("@"); }
}
