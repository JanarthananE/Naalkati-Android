package com.naalkati.android;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Solar approximation for display scaffolding only.
 * Not a certified Panchangam/Thirukanitha engine.
 * Replace/validate against a documented astronomical implementation before production.
 */
public final class SolarCalculator {
    public static class DayTimes {
        public final String sunrise, sunset, rahu, yama, kuligai;
        DayTimes(String sr, String ss, String r, String y, String k) {
            sunrise=sr; sunset=ss; rahu=r; yama=y; kuligai=k;
        }
    }
    private SolarCalculator() {}

    public static DayTimes calculate(LocalDate date, double lat, double lon, ZoneId zone) {
        double n = date.getDayOfYear();
        double lngHour = lon / 15.0;
        double t = n + ((6 - lngHour) / 24.0);
        double m = (0.9856 * t) - 3.289;
        double l = m + (1.916 * Math.sin(Math.toRadians(m)))
                + (0.020 * Math.sin(2 * Math.toRadians(m))) + 282.634;
        l = norm(l);
        double ra = Math.toDegrees(Math.atan(0.91764 * Math.tan(Math.toRadians(l))));
        ra = norm(ra);
        ra += (Math.floor(l/90)*90) - (Math.floor(ra/90)*90);
        ra /= 15.0;
        double sinDec = 0.39782 * Math.sin(Math.toRadians(l));
        double cosDec = Math.cos(Math.asin(sinDec));
        double cosH = (Math.cos(Math.toRadians(90.833)) -
                (sinDec * Math.sin(Math.toRadians(lat))) ) /
                (cosDec * Math.cos(Math.toRadians(lat)));
        if (cosH < -1 || cosH > 1) return new DayTimes("--:--","--:--","--:--","--:--","--:--");
        double h = (360 - Math.toDegrees(Math.acos(cosH))) / 15.0;
        double ut = h + ra - (0.06571 * t) - 6.622 - lngHour;
        double utcHours = ((ut % 24) + 24) % 24;
        ZonedDateTime sr = date.atStartOfDay(ZoneId.of("UTC")).plusNanos((long)(utcHours*3600_000_000_000L)).withZoneSameInstant(zone);
        double tSet = n + ((18 - lngHour) / 24.0);
        double mSet = (0.9856 * tSet) - 3.289;
        double lSet = norm(mSet + 1.916*Math.sin(Math.toRadians(mSet)) + 0.020*Math.sin(2*Math.toRadians(mSet)) + 282.634);
        double raSet = Math.toDegrees(Math.atan(0.91764*Math.tan(Math.toRadians(lSet))));
        raSet = norm(raSet);
        raSet += (Math.floor(lSet/90)*90) - (Math.floor(raSet/90)*90);
        raSet /= 15.0;
        double sinSet = 0.39782*Math.sin(Math.toRadians(lSet));
        double cosSet = Math.cos(Math.asin(sinSet));
        double cosHSet = (Math.cos(Math.toRadians(90.833)) - sinSet*Math.sin(Math.toRadians(lat))) /
                (cosSet*Math.cos(Math.toRadians(lat)));
        double hSet = Math.toDegrees(Math.acos(cosHSet))/15.0;
        double utSet = hSet + raSet - (0.06571*tSet) - 6.622 - lngHour;
        double setHours = ((utSet%24)+24)%24;
        ZonedDateTime ss = date.atStartOfDay(ZoneId.of("UTC")).plusNanos((long)(setHours*3600_000_000_000L)).withZoneSameInstant(zone);

        long daylight = java.time.Duration.between(sr, ss).toMinutes();
        int segment = (int)(daylight / 8);
        int weekday = date.getDayOfWeek().getValue() % 7; // Sunday=0
        int[] rahu = {7,1,6,4,5,3,2};
        int[] yama = {4,3,2,1,0,6,5};
        int[] kuli = {6,5,4,3,2,1,0};
        String r = interval(sr, segment, rahu[weekday]);
        String y = interval(sr, segment, yama[weekday]);
        String k = interval(sr, segment, kuli[weekday]);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault());
        return new DayTimes(sr.format(f), ss.format(f), r, y, k);
    }
    private static String interval(ZonedDateTime start, int seg, int index) {
        if (seg <= 0) return "--:--";
        ZonedDateTime a = start.plusMinutes((long)seg*index);
        ZonedDateTime b = a.plusMinutes(seg);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault());
        return a.format(f) + " – " + b.format(f);
    }
    private static double norm(double x) { return ((x%360)+360)%360; }
}
