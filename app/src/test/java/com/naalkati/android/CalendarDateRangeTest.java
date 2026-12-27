package com.naalkati.android;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;
import java.time.LocalDate;

public class CalendarDateRangeTest {
    @Test public void includesFiftyYearBoundaries() {
        LocalDate today = LocalDate.of(2026, 12, 27);
        assertTrue(CalendarDateRange.contains(today.minusYears(50), today));
        assertTrue(CalendarDateRange.contains(today.plusYears(50), today));
        assertFalse(CalendarDateRange.contains(today.minusYears(50).minusDays(1), today));
        assertFalse(CalendarDateRange.contains(today.plusYears(50).plusDays(1), today));
    }
    @Test public void preventsMovingOutsideRange() {
        LocalDate today = LocalDate.of(2026, 12, 27);
        assertFalse(CalendarDateRange.canMove(today.minusYears(50), -1, today));
        assertFalse(CalendarDateRange.canMove(today.plusYears(50), 1, today));
        assertTrue(CalendarDateRange.canMove(today, -1, today));
        assertTrue(CalendarDateRange.canMove(today, 1, today));
    }
    @Test public void handlesLeapDayCalendarYears() {
        LocalDate today = LocalDate.of(2024, 2, 29);
        assertTrue(CalendarDateRange.contains(LocalDate.of(1974, 2, 28), today));
        assertTrue(CalendarDateRange.contains(LocalDate.of(2074, 2, 28), today));
    }
}