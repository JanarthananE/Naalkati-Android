package com.naalkati.android;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class NaalkatiWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id: ids) {
            RemoteViews v=new RemoteViews(context.getPackageName(), R.layout.widget_naalkati);
            LocalDate d=LocalDate.now();
            v.setTextViewText(R.id.widgetDate, d.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())));
            // Widget uses a clearly labelled Kilinochchi fallback until shared GPS location storage is implemented.
            SolarCalculator.DayTimes t=SolarCalculator.calculate(d,9.67,80.02,ZoneId.systemDefault());
            v.setTextViewText(R.id.widgetSun, "Sunrise "+t.sunrise+"  •  Sunset "+t.sunset);
            v.setTextViewText(R.id.widgetTimes, "Rahu "+t.rahu+"\\nYama "+t.yama+"\\nKuligai "+t.kuligai);
            manager.updateAppWidget(id,v);
        }
    }
}
