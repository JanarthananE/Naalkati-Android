package com.naalkati.android;

import org.junit.Test;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import static org.junit.Assert.*;

public class PanchangEngineTest {
    @Test public void calculatesSunriseTithiForJaffnaCoordinates() {
        String tithi = PanchangEngine.tithi(
                LocalDate.of(2026, 12, 27),
                9.6615, 80.0255,
                ZoneId.of("Asia/Colombo"), Locale.ENGLISH);
        assertNotNull(tithi);
        assertFalse(tithi.trim().isEmpty());
    }
}
