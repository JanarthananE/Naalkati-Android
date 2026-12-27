package com.naalkati.android;

import org.junit.Test;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import static org.junit.Assert.*;

public class PanchangEngineTest {
    @Test public void calculatesAllPanchangLimbsForJaffna() {
        PanchangEngine.DailyData day = PanchangEngine.calculate(
                LocalDate.of(2026, 12, 27), 9.6615, 80.0255,
                ZoneId.of("Asia/Colombo"), Locale.ENGLISH);
        assertNotNull(day);
        assertNotEquals("--:--", day.sunrise);
        assertNotEquals("--:--", day.sunset);
        assertNotEquals("—", day.tithi);
        assertNotEquals("—", day.nakshatra);
        assertNotEquals("—", day.yoga);
        assertNotEquals("—", day.karana);
        assertNotEquals("—", day.rasi);
        assertNotEquals("—", day.nallaNeram);
    }

    @Test public void localizesTithiAndNakshatraForTamil() {
        PanchangEngine.DailyData day = PanchangEngine.calculate(
                LocalDate.of(2026, 12, 27), 9.6615, 80.0255,
                ZoneId.of("Asia/Colombo"), new Locale("ta", "IN"));
        assertNotNull(day.tithi);
        assertNotNull(day.nakshatra);
        assertFalse(day.tithi.isEmpty());
        assertFalse(day.nakshatra.isEmpty());
    }
}
