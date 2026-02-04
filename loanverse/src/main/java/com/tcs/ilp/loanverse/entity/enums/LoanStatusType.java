package com.tcs.ilp.loanverse.entity.enums;


public enum LoanStatusType {
    _1_month_delay("1_month_delay"),
    _2_month_delay("2_month_delay"),
    npa("npa"),
    closed("closed"),
    normal("normal");

    private final String dbValue;
    LoanStatusType(String dbValue) { this.dbValue = dbValue; }
    public String getDbValue() { return dbValue; }

    public static LoanStatusType fromDb(String v) {
        for (var e : values()) if (e.dbValue.equals(v)) return e;
        throw new IllegalArgumentException("Unknown loan_status_type: " + v);
    }
}
