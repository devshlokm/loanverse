
// util/Dates.java
package com.tcs.ilp.loanverse.util;

import java.time.OffsetDateTime;

public class Dates {
    public static OffsetDateTime parseOrNull(String iso) {
        if (iso == null || iso.isBlank()) return null;
        return OffsetDateTime.parse(iso);
    }
}
