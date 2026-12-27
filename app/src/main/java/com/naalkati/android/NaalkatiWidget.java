
package com.naalkati.android;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ArrayList;

public class NaalkatiWidget extends AppWidgetProvider {

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent != null ? intent.getAction() : null;
        if (Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            updateAll(context);
        }
    }

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager manager,
            int[] ids) {

        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    public static void updateAll(Context context) {

        AppWidgetManager manager =
                AppWidgetManager.getInstance(context);

        ComponentName component = new ComponentName(
                context,
                NaalkatiWidget.class
        );

        int[] ids = manager.getAppWidgetIds(component);

        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    private static String findHoliday(Context context, String country, LocalDate date) {
        if (country == null) return null;
        PublicHolidayRepository repository = new PublicHolidayRepository(context);
        String subdivision = new LocationStore(context).getSelectedSubdivision();
        for (PublicHoliday holiday : repository.getCached(country, date.getYear())) {
            boolean regionMatch = subdivision == null || holiday.national || holiday.subdivisionCodes.contains(subdivision);
            if (date.toString().equals(holiday.date) && regionMatch) return holiday.name;
        }
        return null;
    }

    private static void updateWidget(
            Context context,
            AppWidgetManager manager,
            int id) {

        LocationStore store = new LocationStore(context);

        boolean english = store.isEnglish();

        Locale locale = english
                ? Locale.ENGLISH
                : new Locale("ta", "IN");

        RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.widget_naalkati
        );

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern(
                        "EEEE, d MMMM yyyy",
                        locale
                );

        DateTimeFormatter shortDateFormatter =
                DateTimeFormatter.ofPattern(
                        "d MMMM yyyy",
                        locale
                );

        // Header and date
        views.setTextViewText(
                R.id.widgetTitle,
                english
                        ? "DAILY PANCHANGAM"
                        : "தினசரி பஞ்சாங்கம்"
        );

        views.setTextViewText(
                R.id.widgetDate,
                today.format(dateFormatter)
        );

        // Moon illustration - decorative only.
        views.setTextViewText(
                R.id.widgetMoon,
                "🌕"
        );

        // Sunrise-based tithi is calculated by the astronomy engine when coordinates exist.
        views.setTextViewText(R.id.widgetTithi,
                english ? "Tithi: waiting for location" : "திதி: இடத் தகவல் தேவை");

        // Cached public holidays remain available offline.
        String holidayName = findHoliday(context, store.getCountryCode(), today);
        views.setTextViewText(R.id.widgetSpecial, holidayName == null
                ? (english ? "No public holiday listed" : "பொது விடுமுறை பட்டியலில் இல்லை")
                : (english ? "Public holiday: " : "பொது விடுமுறை: ") + holidayName);

        // Next day panel shows date only.
        views.setTextViewText(
                R.id.widgetNext,
                tomorrow.format(shortDateFormatter)
                        + (english
                        ? "\nDaily details not available"
                        : "\nதினசரி விவரங்கள் கிடைக்கவில்லை")
        );

        if (store.hasSavedLocation()) {

            double latitude = store.getLatitude();
            double longitude = store.getLongitude();

            views.setTextViewText(
                    R.id.widgetLocation,
                    store.getLabel()
            );

            SolarCalculator.DayTimes times = SolarCalculator.calculate(today, latitude, longitude, ZoneId.systemDefault(), locale);
            views.setTextViewText(R.id.widgetTithi,
                    (english ? "Tithi: " : "திதி: ") + times.tithi
                    + "\n" + (english ? "Nakshatra: " : "நட்சத்திரம்: ") + times.nakshatra);
            ArrayList<String> visibleFestivals = new ArrayList<>();
            for (int i = 0; i < times.festivals.size(); i++) {
                String type = i < times.festivalTypes.size() ? times.festivalTypes.get(i) : null;
                if (FestivalCategories.isEnabled(store, type)) visibleFestivals.add(times.festivals.get(i));
            }
            String festivalText = visibleFestivals.isEmpty() ? null : String.join(", ", visibleFestivals);
            String specialText = holidayName == null ? "" : (english ? "Public holiday: " : "பொது விடுமுறை: ") + holidayName;
            if (festivalText != null) {
                if (!specialText.isEmpty()) specialText += "\n";
                specialText += (english ? "Festival: " : "திருநாள்: ") + festivalText;
            }
            if (specialText.isEmpty()) specialText = english ? "No holiday or festival listed" : "விடுமுறை அல்லது திருநாள் பட்டியலில் இல்லை";
            views.setTextViewText(R.id.widgetSpecial, specialText);
            views.setTextViewText(
                    R.id.widgetSun,
                    english
                            ? "Sunrise: " + times.sunrise
                                + "  |  Sunset: " + times.sunset
                            : "சூரிய உதயம்: " + times.sunrise
                                + "  |  அஸ்தமனம்: " + times.sunset
            );

            views.setTextViewText(
                    R.id.widgetTimes,
                    english
                            ? "Nalla Neram: " + times.nallaNeram
                                + "\nRahu Kalam: " + times.rahu
                                + "\nYamagandam: " + times.yama
                                + "\nKuligai: " + times.kuligai
                            : "நல்ல நேரம்: " + times.nallaNeram
                                + "\nராகு காலம்: " + times.rahu
                                + "\nஎமகண்டம்: " + times.yama
                                + "\nகுளிகை: " + times.kuligai
            );

        } else {

            views.setTextViewText(
                    R.id.widgetLocation,
                    english
                            ? "Detecting device location..."
                            : "சாதனத்தின் இடம் கண்டறியப்படுகிறது..."
            );
            views.setTextViewText(R.id.widgetTithi,
                    english ? "Tithi: waiting for location" : "திதி: இடத் தகவல் தேவை");

            views.setTextViewText(
                    R.id.widgetSun,
                    english
                            ? "Sunrise: --  |  Sunset: --"
                            : "சூரிய உதயம்: --  |  அஸ்தமனம்: --"
            );

            views.setTextViewText(
                    R.id.widgetTimes,
                    english
                            ? "Nalla Neram: --"
                                + "\nRahu Kalam: --"
                                + "\nYamagandam: --"
                                + "\nKuligai: --"
                            : "நல்ல நேரம்: --"
                                + "\nராகு காலம்: --"
                                + "\nஎமகண்டம்: --"
                                + "\nகுளிகை: --"
            );
        }

        // Open Naalkati when the widget is tapped.
        Intent intent = new Intent(
                context,
                MainActivity.class
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        views.setOnClickPendingIntent(
                R.id.widgetRoot,
                pendingIntent
        );

        manager.updateAppWidget(id, views);
    }
}
