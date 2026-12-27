package com.naalkati.android;

import static org.junit.Assert.*;
import org.junit.Test;
import java.util.List;

public class PublicHolidayRepositoryTest {
    @Test public void parsesValidHolidayRecordsAndSkipsInvalidOnes() {
        String json = "["
                + "{\"date\":\"2026-01-01\",\"name\":\"New Year\",\"countryCode\":\"LK\",\"nationalHoliday\":true,\"subdivisionCodes\":[\"LK-1\"]},"
                + "{\"date\":\"not-a-date\",\"name\":\"Bad date\"},"
                + "{\"date\":\"2026-02-01\",\"name\":\"\"}"
                + "]";
        List<PublicHoliday> holidays = PublicHolidayRepository.parse(json, "LK");
        assertEquals(1, holidays.size());
        assertEquals("New Year", holidays.get(0).name);
        assertEquals("LK", holidays.get(0).countryCode);
        assertTrue(holidays.get(0).national);
        assertEquals("LK-1", holidays.get(0).subdivisionCodes.get(0));
    }

    @Test public void rejectsInvalidCountryCodes() {
        assertEquals("LK", PublicHolidayRepository.normalizeCountry(" lk "));
        assertNull(PublicHolidayRepository.normalizeCountry("LKA"));
        assertNull(PublicHolidayRepository.normalizeCountry(null));
    }

    @Test public void malformedOrEmptyJsonReturnsNoRecords() {
        assertTrue(PublicHolidayRepository.parse("not json", "LK").isEmpty());
        assertTrue(PublicHolidayRepository.parse(null, "LK").isEmpty());
    }
}
