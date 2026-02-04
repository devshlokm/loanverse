
package com.tcs.ilp.loanverse.security;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minimal JSON helper to extract primitive fields from a flat JSON object.
 * NOT a full JSON parser—intended only for parsing JWT payload claims.
 */
public final class JsonMini {
    private JsonMini() {}

    // Matches: "key": "value"
    private static String extractString(String json, String key) {
        String regex = "\""+Pattern.quote(key)+"\"\\s*:\\s*\"([^\"]*)\"";
        Matcher m = Pattern.compile(regex).matcher(json);
        return m.find() ? m.group(1) : null;
    }

    // Matches: "key": 12345
    private static Long extractLong(String json, String key) {
        String regex = "\""+Pattern.quote(key)+"\"\\s*:\\s*([0-9]+)";
        Matcher m = Pattern.compile(regex).matcher(json);
        return m.find() ? Long.parseLong(m.group(1)) : null;
    }

    public static String getString(String json, String key) { return extractString(json, key); }
    public static Long getLong(String json, String key) { return extractLong(json, key); }
}
