package com.naalkati.android;

import com.misrilibrary.tithi.Location;
import com.misrilibrary.tithi.model.MonthSystem;
import com.misrilibrary.tithi.Panchang;
import com.misrilibrary.tithi.PanchangAt;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Sunrise/sunset and traditional weekday segments from the astronomy engine.
 * Nalla Neram is intentionally not inferred or labelled verified.
 */
public final class SolarCalculator {
    public static class DayTimes {
        public final String sunrise, sunset, rahu, yama, kuligai;
        DayTimes(String sr, String ss, String r, String y, String k) {
            sunrise = sr; sunset = ss; rahu = r; yama = y; kuligai = k;
        }
    }

    private SolarCalculator() { }

    public static DayTimes calculate(LocalDate date, double lat, double lon, ZoneId zone) {
        try {
            ZoneOffset offset = zone.getRules().getOffset(date.atStartOfDay(zone).toInstant());
            Panchang panchang = new Panchang(MonthSystem.PURNIMANT);
            PanchangAt at = panchang.at(Location.at(lat, lon, Duration.ofSeconds(offset.getTotalSeconds())));
            ZonedDateTime sunrise = at.sunrise(date).atZone(zone);
            ZonedDateTime sunset = at.sunset(date).atZone(zone);
            long daylight = Duration.between(sunrise, sunset).toMinutes();
            int segment = (int) (daylight / 8);
            int weekday = date.getDayOfWeek().getValue() % 7; // Sunday=0
            int[] rahu = {7, 1, 6, 4, 5, 3, 2};
            int[] yama = {4, 3, 2, 1, 0, 6, 5};
            int[] kuli = {6, 5, 4, 3, 2, 1, 0};
            DateTimeFormatter format = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault());
            return new DayTimes(sunrise.format(format), sunset.format(format),
                    interval(sunrise, segment, rahu[weekday], format),
                    interval(sunrise, segment, yama[weekday], format),
                    interval(sunrise, segment, kuli[weekday], format));
        } catch (RuntimeException error) {
            return new DayTimes("--:--", "--:--", "--:--", "--:--", "--:--");
        }
    }

    private static String interval(ZonedDateTime start, int segment, int index, DateTimeFormatter format) {
        if (segment <= 0) return "--:--";
        ZonedDateTime from = start.plusMinutes((long) segment * index);
        ZonedDateTime to = from.plusMinutes(segment);
        return from.format(format) + " – " + to.format(format);
    }
}
