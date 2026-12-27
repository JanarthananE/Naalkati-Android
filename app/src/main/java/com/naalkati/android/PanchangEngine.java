package com.naalkati.android;

import com.misrilibrary.tithi.Location;
import com.misrilibrary.tithi.model.MonthSystem;
import com.misrilibrary.tithi.Panchang;
import com.misrilibrary.tithi.PanchangAt;
import com.misrilibrary.tithi.model.TithiInfo;
import com.misrilibrary.tithi.model.Paksha;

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
        if (locale != null && "ta".equals(locale.getLanguage())) {
            String month = tamilMonth(info.getMonth().getDisplayName());
            String paksha = info.getPaksha() == Paksha.SHUKLA ? "வளர்பிறை" : "தேய்பிறை";
            String tithi = tamilTithi(info.getTithiName());
            return (info.isAdhika() ? "அதிக " : "") + month + " " + paksha + " " + tithi;
        }
        return info.getDisplayName();
    }

    private static String tamilTithi(String value) {
        switch (value) {
            case "Pratipada": return "பிரதமை";
            case "Dwitiya": return "துவிதியை";
            case "Tritiya": return "திரிதியை";
            case "Chaturthi": return "சதுர்த்தி";
            case "Panchami": return "பஞ்சமி";
            case "Shashthi": return "சஷ்டி";
            case "Saptami": return "சப்தமி";
            case "Ashtami": return "அஷ்டமி";
            case "Navami": return "நவமி";
            case "Dashami": return "தசமி";
            case "Ekadashi": return "ஏகாதசி";
            case "Dwadashi": return "துவாதசி";
            case "Trayodashi": return "திரயோதசி";
            case "Chaturdashi": return "சதுர்த்தசி";
            case "Purnima": return "பௌர்ணமி";
            case "Amavasya": return "அமாவாசை";
            default: return value;
        }
    }

    private static String tamilMonth(String value) {
        switch (value) {
            case "Chaitra": return "சித்திரை";
            case "Vaishakha": return "வைகாசி";
            case "Jyeshtha": return "ஆனி";
            case "Ashadha": return "ஆடி";
            case "Shravana": return "ஆவணி";
            case "Bhadrapada": return "புரட்டாசி";
            case "Ashvina": return "ஐப்பசி";
            case "Kartika": return "கார்த்திகை";
            case "Margashirsha": return "மார்கழி";
            case "Pausha": return "தை";
            case "Magha": return "மாசி";
            case "Phalguna": return "பங்குனி";
            default: return value;
        }
    }
}
