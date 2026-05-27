package com.firstclub.membership.enums;

public enum DurationType {
    MONTHLY(1),
    QUARTERLY(3),
    YEARLY(12);

    private final int months;

    DurationType(int months) {
        this.months = months;
    }

    public int getMonths() {
        return months;
    }
}
