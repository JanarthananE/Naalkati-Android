package com.naalkati.android;

import java.time.LocalDate;

/** Shared 50-year calendar navigation boundary logic. */
public final class CalendarDateRange {
    private CalendarDateRange() { }
    public static LocalDate minimum(LocalDate today) { return today.minusYears(50); }
    public static LocalDate maximum(LocalDate today) { return today.plusYears(50); }
    public static boolean contains(LocalDate date, LocalDate today) {
        return date != null && !date.isBefore(minimum(today)) && !date.isAfter(maximum(today));
    }
    public static boolean canMove(LocalDate selected, int dayDelta, LocalDate today) {
        return selected != null && contains(selected.plusDays(dayDelta), today);
    }
}