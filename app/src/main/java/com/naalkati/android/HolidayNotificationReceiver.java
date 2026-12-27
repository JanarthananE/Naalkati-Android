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
import java.util.Calendar;
import java.util.List;

public final class HolidayNotificationReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "naalkati_public_holidays";
    private static final int REQUEST_CODE = 7124;

    @Override public void onReceive(Context context, Intent intent) {
        LocationStore store = new LocationStore(context);
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())
                || Intent.ACTION_TIMEZONE_CHANGED.equals(intent.getAction())) {
            if (store.areHolidayNotificationsEnabled()) schedule(context);
            return;
        }
        if (!store.areHolidayNotificationsEnabled()) return;
        if (Build.VERSION.SDK_INT >= 33
                && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        String country = store.getCountryCode();
        if (country == null) return;
        LocalDate today = LocalDate.now();
        List<PublicHoliday> holidays = new PublicHolidayRepository(context).getCached(country, today.getYear());
        for (PublicHoliday holiday : holidays) {
            if (today.toString().equals(holiday.date)) {
                NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (Build.VERSION.SDK_INT >= 26) {
                    manager.createNotificationChannel(new NotificationChannel(CHANNEL,
                            store.isEnglish() ? "Public holidays" : "பொது விடுமுறைகள்", NotificationManager.IMPORTANCE_DEFAULT));
                }
                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle(store.isEnglish() ? "Naalkati • Public holiday" : "நாள்காட்டி • பொது விடுமுறை")
                        .setContentText(holiday.name)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(holiday.name))
                        .setAutoCancel(true);
                NotificationManagerCompat.from(context).notify(REQUEST_CODE, builder.build());
                break;
            }
        }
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
