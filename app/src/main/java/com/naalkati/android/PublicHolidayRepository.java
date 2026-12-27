package com.naalkati.android;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Free public-holiday source adapter for Nager.Date v4.
 * Results are cached per country/year so previously downloaded holidays remain
 * available without a network connection. Coverage depends on the provider.
 */
public final class PublicHolidayRepository {
    private static final String PREFS = "naalkati_public_holidays";
    private static final String BASE_URL = "https://nagerholidays.com/api/v4/Holidays/";
    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 15000;

    private final SharedPreferences cache;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public interface Callback {
        void onResult(List<PublicHoliday> holidays, boolean fromCache, String error);
    }

    public PublicHolidayRepository(Context context) {
        cache = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void load(String countryCode, int year, Callback callback) {
        final String country = normalizeCountry(countryCode);
        if (country == null || year < 1900 || year > 2100) {
            mainHandler.post(() -> callback.onResult(Collections.emptyList(), false,
                    "A valid ISO country code and year (1900–2100) are required."));
            return;
        }
        executor.execute(() -> {
            String key = cacheKey(country, year);
            List<PublicHoliday> cached = parse(cache.getString(key, null), country);
            try {
                String json = download(country, year);
                List<PublicHoliday> holidays = parse(json, country);
                cache.edit().putString(key, json).apply();
                mainHandler.post(() -> callback.onResult(holidays, false, null));
            } catch (Exception exception) {
                if (!cached.isEmpty()) {
                    mainHandler.post(() -> callback.onResult(cached, true,
                            "Offline: showing previously saved holiday data."));
                } else {
                    mainHandler.post(() -> callback.onResult(Collections.emptyList(), false,
                            "Holiday service unavailable; no offline copy exists."));
                }
            }
        });
    }

    public List<PublicHoliday> getCached(String countryCode, int year) {
        String country = normalizeCountry(countryCode);
        if (country == null) return Collections.emptyList();
        return parse(cache.getString(cacheKey(country, year), null), country);
    }

    static String normalizeCountry(String code) {
        if (code == null) return null;
        String value = code.trim().toUpperCase(java.util.Locale.ROOT);
        return value.matches("[A-Z]{2}") ? value : null;
    }

    static List<PublicHoliday> parse(String json, String fallbackCountry) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyList();
        List<PublicHoliday> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                String date = item.optString("date", "");
                String name = item.optString("name", "");
                String country = item.optString("countryCode", fallbackCountry);
                if (date.matches("\\d{4}-\\d{2}-\\d{2}") && !name.trim().isEmpty()) {
                    List<String> subdivisions = new ArrayList<>();
                    JSONArray codes = item.optJSONArray("subdivisionCodes");
                    if (codes != null) {
                        for (int codeIndex = 0; codeIndex < codes.length(); codeIndex++) {
                            String code = codes.optString(codeIndex, "");
                            if (!code.trim().isEmpty()) subdivisions.add(code);
                        }
                    }
                    result.add(new PublicHoliday(date, name, country,
                            item.optBoolean("nationalHoliday", false), subdivisions));
                }
            }
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(result);
    }

    private static String download(String country, int year) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(
                BASE_URL + country + "/" + year).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "Naalkati-Android");
        try {
            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            if (status < 200 || status >= 300) {
                throw new IllegalStateException("Holiday provider returned HTTP " + status);
            }
            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
            }
            return body.toString();
        } finally {
            connection.disconnect();
        }
    }

    private static String cacheKey(String country, int year) {
        return "holidays_" + country + "_" + year;
    }
}
