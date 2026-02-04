package com.tcs.ilp.loanverse.util;

public class Masking {
    public static String maskEmail(String email) {
        if (email == null) return null;
        int at = email.indexOf('@');
        if (at <= 1) return "***" + email.substring(at);
        return email.charAt(0) + "***" + email.substring(at);
    }
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return "****";
        return "******" + phone.substring(phone.length()-4);
    }
    public static String maskPan(String pan) {
        if (pan == null || pan.length() < 10) return "**********";
        return pan.substring(0,2) + "******" + pan.substring(8);
    }
    public static String maskAadhaar(String a) {
        if (a == null || a.length() < 12) return "************";
        return "********" + a.substring(8);
    }
}
