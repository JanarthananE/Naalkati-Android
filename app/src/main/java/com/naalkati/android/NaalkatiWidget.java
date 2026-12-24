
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

public class NaalkatiWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context,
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
                context, NaalkatiWidget.class);

        int[] ids = manager.getAppWidgetIds(component);

        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    private static void updateWidget(Context context,
                                     AppWidgetManager manager,
                                     int id) {

        LocationStore store = new LocationStore(context);
        boolean english = store.isEnglish();

        Locale locale = english
                ? Locale.ENGLISH
                : new Locale("ta", "IN");

        RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.widget_naalkati);

        LocalDate date = LocalDate.now();

        String dateText = date.format(
                DateTimeFormatter.ofPattern(
                        "EEEE, d MMMM yyyy", locale));

        views.setTextViewText(
                R.id.widgetTitle, "நாள்காட்டி • NAALKATI");

        views.setTextViewText(R.id.widgetDate, dateText);

        if (store.hasSavedLocation()) {

            views.setTextViewText(
                    R.id.widgetLocation,
                    store.getLabel());

            SolarCalculator.DayTimes times =
                    SolarCalculator.calculate(
                            date,
                            store.getLatitude(),
                            store.getLongitude(),
                            ZoneId.systemDefault());

            views.setTextViewText(
                    R.id.widgetSun,
                    english
                            ? "Sunrise: " + times.sunrise
                                + "  |  Sunset: " + times.sunset
                            : "சூரிய உதயம்: " + times.sunrise
                                + "  |  அஸ்தமனம்: " + times.sunset);

            views.setTextViewText(
                    R.id.widgetTimes,
                    english
                            ? "Rahu: " + times.rahu
                                + "\nYamagandam: " + times.yama
                                + "\nKuligai: " + times.kuligai
                            : "ராகு காலம்: " + times.rahu
                                + "\nஎமகண்டம்: " + times.yama
                                + "\nகுளிகை: " + times.kuligai);

        } else {

            views.setTextViewText(
                    R.id.widgetLocation,
                    english
                            ? "Location not selected"
                            : "இடம் தேர்ந்தெடுக்கப்படவில்லை");

            views.setTextViewText(
                    R.id.widgetSun, "--");

            views.setTextViewText(
                    R.id.widgetTimes, "--");
        }

        Intent intent = new Intent(context, MainActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);

        views.setOnClickPendingIntent(
                R.id.widgetRoot, pendingIntent);

        manager.updateAppWidget(id, views);
    }
}
