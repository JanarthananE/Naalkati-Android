
package com.naalkati.android;

import android.content.Context;
import android.content.SharedPreferences;

public class LocationStore {

    private static final String PREFS = "naalkati_location";

    private static final String KEY_LAT = "latitude";
    private static final String KEY_LON = "longitude";
    private static final String KEY_LABEL = "label";
    private static final String KEY_SELECTED = "is_selected";
    private static final String KEY_COUNTRY = "country_code";
    private static final String KEY_COUNTRY_OVERRIDE = "holiday_country_override";
    private static final String KEY_SUBDIVISION = "holiday_subdivision";

    private final SharedPreferences prefs;

    public LocationStore(Context context) {
        prefs = context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );
    }

    public void save(double latitude, double longitude, String label) {
        prefs.edit()
                .putFloat(KEY_LAT, (float) latitude)
                .putFloat(KEY_LON, (float) longitude)
                .putString(KEY_LABEL, label)
                .putBoolean(KEY_SELECTED, true)
                .apply();
    }

    public boolean hasSavedLocation() {
        return prefs.getBoolean(KEY_SELECTED, false);
    }

    public double getLatitude() {
        return prefs.getFloat(KEY_LAT, 0f);
    }

    public double getLongitude() {
        return prefs.getFloat(KEY_LON, 0f);
    }

    public String getLabel() {
        return prefs.getString(KEY_LABEL, "Location not selected");
    }

    public void saveCountryCode(String countryCode) { if (!isHolidayCountryOverridden() && countryCode != null && countryCode.matches("(?i)[a-z]{2}")) prefs.edit().putString(KEY_COUNTRY, countryCode.toUpperCase(java.util.Locale.ROOT)).apply(); }
    public void saveSelectedHolidayCountryCode(String countryCode) { if (countryCode != null && countryCode.matches("(?i)[a-z]{2}")) prefs.edit().putString(KEY_COUNTRY, countryCode.toUpperCase(java.util.Locale.ROOT)).putBoolean(KEY_COUNTRY_OVERRIDE, true).apply(); }
    public String getCountryCode() { return prefs.getString(KEY_COUNTRY, null); }
    public boolean isHolidayCountryOverridden() { return prefs.getBoolean(KEY_COUNTRY_OVERRIDE, false); }
    public void saveSelectedSubdivision(String code) { prefs.edit().putString(KEY_SUBDIVISION, code).apply(); }
    public String getSelectedSubdivision() { return prefs.getString(KEY_SUBDIVISION, null); }

    public void setHolidayNotificationsEnabled(boolean enabled) { prefs.edit().putBoolean("holiday_notifications", enabled).apply(); }
    public boolean areHolidayNotificationsEnabled() { return prefs.getBoolean("holiday_notifications", false); }
    public void setFestivalNotificationsEnabled(boolean enabled) { prefs.edit().putBoolean("festival_notifications", enabled).apply(); }
    public boolean areFestivalNotificationsEnabled() { return prefs.getBoolean("festival_notifications", false); }
    public void setFestivalCategoryEnabled(String category, boolean enabled) { prefs.edit().putBoolean("festival_category_" + category, enabled).apply(); }
    public boolean isFestivalCategoryEnabled(String category) { return prefs.getBoolean("festival_category_" + category, true); }

    public void clear() {
        prefs.edit().clear().apply();
    }
    
public void saveLanguage(boolean english) {
    prefs.edit()
            .putBoolean("english_language", english)
            .apply();
}

public boolean isEnglish() {
    return prefs.getBoolean("english_language", false);
}
}
