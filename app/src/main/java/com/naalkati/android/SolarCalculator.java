package com.naalkati.android;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Locale;
import java.util.List;

/** Compatibility adapter for the dashboard and widget, backed by PanchangEngine. */
public final class SolarCalculator {
    public static class DayTimes {
        public final String sunrise, sunset, rahu, yama, kuligai, nallaNeram;
        public final String tithi, nakshatra, yoga, karana, rasi;
        public final List<String> festivals, festivalTypes;

        DayTimes(PanchangEngine.DailyData data) {
            sunrise = data.sunrise; sunset = data.sunset; rahu = data.rahu;
            yama = data.yama; kuligai = data.kuligai; nallaNeram = data.nallaNeram;
            tithi = data.tithi; nakshatra = data.nakshatra; yoga = data.yoga;
            karana = data.karana; rasi = data.rasi; festivals = data.festivals; festivalTypes = data.festivalTypes;
        }

        static DayTimes unavailable() {
            return new DayTimes(new PanchangEngine.DailyData("--:--", "--:--", "--:--",
                    "--:--", "--:--", "—", "—", "—", "—", "—", "—", Collections.emptyList(), Collections.emptyList()));
        }
    }

    private SolarCalculator() { }

    public static DayTimes calculate(LocalDate date, double latitude, double longitude, ZoneId zone) {
        try {
            return new DayTimes(PanchangEngine.calculate(date, latitude, longitude, zone, Locale.getDefault()));
        } catch (RuntimeException error) {
            return DayTimes.unavailable();
        }
    }

    public static DayTimes calculate(LocalDate date, double latitude, double longitude,
                                     ZoneId zone, Locale locale) {
        try {
            return new DayTimes(PanchangEngine.calculate(date, latitude, longitude, zone, locale));
        } catch (RuntimeException error) {
            return DayTimes.unavailable();
        }
    }
}
