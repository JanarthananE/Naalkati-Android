package com.naalkati.android;

import com.misrilibrary.tithi.Location;
import com.misrilibrary.tithi.model.MonthSystem;
import com.misrilibrary.tithi.Panchang;
import com.misrilibrary.tithi.PanchangAt;
import com.misrilibrary.tithi.model.TithiInfo;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Locale;

/**
 * Sunrise-based Tithi adapter. The upstream engine validates its city correction
 * tables against Swiss Ephemeris; raw coordinates use its documented Meeus fallback.
 * This does not claim to calculate Nakshatra, Yoga, Karana, Rasi or Thirukanitha rules.
 */
public final class PanchangEngine {
    private PanchangEngine() { }

    public static String tithi(LocalDate date, double latitude, double longitude,
                               ZoneId zone, Locale locale) {
        ZoneOffset offset = zone.getRules().getOffset(date.atStartOfDay(zone).toInstant());
        Duration utcOffset = Duration.ofSeconds(offset.getTotalSeconds());
        Panchang panchang = new Panchang(MonthSystem.PURNIMANT);
        PanchangAt at = panchang.at(Location.at(latitude, longitude, utcOffset));
        TithiInfo info = at.tithiOnDate(date);
        return info.getDisplayName();
    }
}
