package com.naalkati.android;

import org.junit.Test;
import java.time.LocalDate;
import java.time.ZoneId;
import static org.junit.Assert.*;

public class SolarCalculatorTest {
    @Test public void returnsSolarTimingsForJaffna() {
        SolarCalculator.DayTimes times = SolarCalculator.calculate(LocalDate.of(2026, 12, 27), 9.6615, 80.0255, ZoneId.of("Asia/Colombo"));
        assertNotEquals("--:--", times.sunrise);
        assertNotEquals("--:--", times.sunset);
        assertNotEquals("--:--", times.rahu);
        assertNotEquals("--:--", times.yama);
        assertNotEquals("--:--", times.kuligai);
    }
}
