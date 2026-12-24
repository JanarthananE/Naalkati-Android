package com.naalkati.android;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.view.View;

import androidx.core.app.ActivityCompat;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class MainActivity extends Activity {

    private LocalDate selected = LocalDate.now();

    // Existing fallback location; not a verified GPS fix.
    private double lat = 9.67;
    private double lon = 80.02;

    private boolean english = false;

    private TextView dateText, weekday, location;
    private TextView specialDay, sourceStatus;
    private TextView sectionTitle, calendarHint;

    private Button prevDay, nextDay;
    private Button languageButton, locationButton;

    private static final int LOCATION_REQ = 42;

    private final Locale tamilLocale = new Locale("ta", "IN");

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        setContentView(R.layout.activity_main);

        dateText = findViewById(R.id.dateText);
        weekday = findViewById(R.id.weekday);
        location = findViewById(R.id.location);

        specialDay = findViewById(R.id.specialDay);
        sourceStatus = findViewById(R.id.sourceStatus);

        sectionTitle = findViewById(R.id.sectionTitle);
        calendarHint = findViewById(R.id.calendarHint);

        prevDay = findViewById(R.id.prevDay);
        nextDay = findViewById(R.id.nextDay);
        languageButton = findViewById(R.id.languageButton);
        locationButton = findViewById(R.id.locationButton);

        prevDay.setOnClickListener(v -> {
            selected = selected.minusDays(1);
            render();
        });

        nextDay.setOnClickListener(v -> {
            selected = selected.plusDays(1);
            render();
        });

        languageButton.setOnClickListener(v -> {
            english = !english;
            render();
        });

        locationButton.setOnClickListener(v -> requestLocation());

        render();
        requestLocation();
    }

    private Locale currentLocale() {
        return english ? Locale.ENGLISH : tamilLocale;
    }

    private String text(String tamil, String englishText) {
        return english ? englishText : tamil;
    }

    private void requestLocation() {

        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_REQ
            );

            location.setText(text(
                    "இட அனுமதி தேவை",
                    "Location permission required"
            ));

            return;
        }

        try {
            LocationManager lm =
                    (LocationManager) getSystemService(LOCATION_SERVICE);

            Location l = null;

            if (lm != null) {
                l = lm.getLastKnownLocation(
                        LocationManager.GPS_PROVIDER);

                if (l == null) {
                    l = lm.getLastKnownLocation(
                            LocationManager.NETWORK_PROVIDER);
                }
            }

            if (l != null) {
                lat = l.getLatitude();
                lon = l.getLongitude();

                location.setText(String.format(
                        Locale.US,
                        "GPS: %.4f, %.4f • %s",
                        lat,
                        lon,
                        ZoneId.systemDefault().getId()
                ));

            } else {
                location.setText(text(
                        "GPS இடம் இன்னும் கிடைக்கவில்லை",
                        "GPS location not yet available"
                ));
            }

        } catch (SecurityException e) {
            location.setText(text(
                    "இட அனுமதி கிடைக்கவில்லை",
                    "Location permission unavailable"
            ));

        } catch (Exception e) {
            location.setText(text(
                    "இடம் கிடைக்கவில்லை",
                    "Location unavailable"
            ));
        }

        render();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] results) {

        super.onRequestPermissionsResult(
                requestCode, permissions, results);

        if (requestCode == LOCATION_REQ) {

            if (results.length > 0
                    && results[0] == PackageManager.PERMISSION_GRANTED) {

                requestLocation();

            } else {
                location.setText(text(
                        "இட அனுமதி மறுக்கப்பட்டது",
                        "Location permission denied"
                ));
            }
        }
    }

    private void render() {

        Locale locale = currentLocale();

        ZoneId zone = ZoneId.systemDefault();

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern(
                        "d MMMM uuuu",
                        locale
                );

        dateText.setText(selected.format(dateFormatter));

        weekday.setText(
                selected.getDayOfWeek().getDisplayName(
                        TextStyle.FULL,
                        locale
                )
        );

        sectionTitle.setText(text(
                "இன்றைய பஞ்சாங்கம்",
                "DAILY PANCHANGAM"
        ));

        prevDay.setContentDescription(text(
                "முந்தைய நாள்",
                "Previous day"
        ));

        nextDay.setContentDescription(text(
                "அடுத்த நாள்",
                "Next day"
        ));

        languageButton.setText(text(
                "ENGLISH",
                "தமிழ்"
        ));

        locationButton.setText(text(
                "GPS",
                "GPS"
        ));

        SolarCalculator.DayTimes t =
                SolarCalculator.calculate(
                        selected,
                        lat,
                        lon,
                        zone
                );

        tile(
                R.id.sunriseTile,
                text("சூரிய உதயம்", "Sunrise"),
                t.sunrise
        );

        tile(
                R.id.sunsetTile,
                text("சூரிய அஸ்தமனம்", "Sunset"),
                t.sunset
        );

        tile(
                R.id.rahuTile,
                text("ராகு காலம்", "Rahu Kalam"),
                t.rahu
        );

        tile(
                R.id.yamaTile,
                text("எமகண்டம்", "Yamagandam"),
                t.yama
        );

        tile(
                R.id.kuligaiTile,
                text("குளிகை", "Kuligai"),
                t.kuligai
        );

        tile(
                R.id.nallaTile,
                text("நல்ல நேரம்", "Nalla Neram"),
                text("சரிபார்க்கப்படவில்லை", "Not verified")
        );

        specialDay.setText(text(
                "சிறப்பு நாள் / விடுமுறை: தரவு மூலம் இணைக்கப்படவில்லை",
                "Special day / holiday: data source not connected"
        ));

        sourceStatus.setText(text(
                "திருக்கணித இயந்திரம், சரிபார்க்கப்பட்ட நல்ல நேரம் மற்றும் உலகளாவிய விடுமுறை தரவு இன்னும் இணைக்கப்படவில்லை.",
                "Thirukanitha engine, verified Nalla Neram and worldwide holiday provider are not configured."
        ));

        calendarHint.setText(text(
                "தேதியை மாற்ற இடது அல்லது வலது அம்புகளைப் பயன்படுத்தவும். 100 ஆண்டு வரம்பு.",
                "Use the left and right arrows to browse dates. 100-year range."
        ));
    }

    private void tile(int id, String title, String value) {

        View view = findViewById(id);

        TextView titleView =
                view.findViewById(R.id.tileTitle);

        TextView valueView =
                view.findViewById(R.id.tileValue);

        titleView.setText(title);
        valueView.setText(value);
    }
}
