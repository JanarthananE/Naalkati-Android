package com.naalkati.android;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public final class HolidayNotificationReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "naalkati_observances";
    private static final int REQUEST_CODE = 7124;

    @Override public void onReceive(Context context, Intent intent) {
        LocationStore store = new LocationStore(context);
        boolean holidaysEnabled = store.areHolidayNotificationsEnabled();
        boolean festivalsEnabled = store.areFestivalNotificationsEnabled();

        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())
                || Intent.ACTION_TIMEZONE_CHANGED.equals(intent.getAction())) {
            if (holidaysEnabled || festivalsEnabled) schedule(context);
            return;
        }
        if (!holidaysEnabled && !festivalsEnabled) return;
        if (Build.VERSION.SDK_INT >= 33
                && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) return;

        LocalDate today = LocalDate.now();
        List<String> messages = new ArrayList<>();

        if (holidaysEnabled) {
            String country = store.getCountryCode();
            if (country != null) {
                List<PublicHoliday> holidays = new PublicHolidayRepository(context)
                        .getCached(country, today.getYear());
                String subdivision = store.getSelectedSubdivision();
                for (PublicHoliday holiday : holidays) {
                    boolean regionMatch = subdivision == null || holiday.national
                            || holiday.subdivisionCodes.contains(subdivision);
                    if (today.toString().equals(holiday.date) && regionMatch) {
                        messages.add((store.isEnglish() ? "Public holiday: " : "பொது விடுமுறை: ") + holiday.name);
                    }
                }
            }
        }

        if (festivalsEnabled && store.hasSavedLocation()) {
            try {
                Locale locale = store.isEnglish() ? Locale.ENGLISH : new Locale("ta", "IN");
                PanchangEngine.DailyData day = PanchangEngine.calculate(today,
                        store.getLatitude(), store.getLongitude(), ZoneId.systemDefault(), locale);
                List<String> selectedFestivals = new ArrayList<>();
                for (int i = 0; i < day.festivals.size(); i++) {
                    String type = i < day.festivalTypes.size() ? day.festivalTypes.get(i) : null;
                    if (FestivalCategories.isEnabled(store, type)) selectedFestivals.add(day.festivals.get(i));
                }
                if (!selectedFestivals.isEmpty()) {
                    messages.add((store.isEnglish() ? "Festival: " : "திருநாள்: ")
                            + String.join(", ", selectedFestivals));
                }
            } catch (RuntimeException ignored) {
                // No notification is sent if the daily Panchang cannot be calculated.
            }
        }

        if (messages.isEmpty()) return;
        String body = android.text.TextUtils.join("\n", messages);
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(new NotificationChannel(CHANNEL,
                    store.isEnglish() ? "Naalkati observances" : "நாள்காட்டி சிறப்பு நாட்கள்",
                    NotificationManager.IMPORTANCE_DEFAULT));
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(store.isEnglish() ? "Naalkati • Today's observances" : "நாள்காட்டி • இன்றைய சிறப்பு")
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true);
        NotificationManagerCompat.from(context).notify(REQUEST_CODE, builder.build());
    }

    public static void schedule(Context context) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        Intent intent = new Intent(context, HolidayNotificationReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, 7);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) next.add(Calendar.DAY_OF_YEAR, 1);
        alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, pending);
    }

    public static void cancel(Context context) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, HolidayNotificationReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (alarms != null) alarms.cancel(pending);
        pending.cancel();
    }
}
