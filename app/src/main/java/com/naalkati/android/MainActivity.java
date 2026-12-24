
package com.naalkati.android;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.view.View;

import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private LocalDate selected = LocalDate.now();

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

    private LocationStore locationStore;
    private LocationManager locationManager;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private LocationListener gpsListener;
    private Runnable gpsTimeout;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        setContentView(R.layout.activity_main);

        locationStore = new LocationStore(this);
        english = locationStore.isEnglish();
        locationManager = (LocationManager)
                getSystemService(LOCATION_SERVICE);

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

        if (locationStore.hasSavedLocation()) {
            lat = locationStore.getLatitude();
            lon = locationStore.getLongitude();
        }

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
    locationStore.saveLanguage(english);
    render();
    NaalkatiWidget.updateAll(this);
});

        locationButton.setOnClickListener(v -> showLocationOptions());

        render();
    }

    private Locale currentLocale() {
        return english ? Locale.ENGLISH : tamilLocale;
    }

    private String text(String tamil, String englishText) {
        return english ? englishText : tamil;
    }

    private void showLocationOptions() {

        String[] options = {
                text("GPS மூலம் இடத்தைப் பெறுக", "Use GPS location"),
                text("நகரம் / ஊரைத் தேடுக", "Search city / town")
        };

        new AlertDialog.Builder(this)
                .setTitle(text("இடத்தைத் தேர்ந்தெடுக்கவும்",
                        "Choose location"))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        requestGpsLocation();
                    } else {
                        showCitySearch();
                    }
                })
                .setNegativeButton(text("ரத்து", "Cancel"), null)
                .show();
    }

    private boolean hasLocationPermission() {
        return ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestGpsLocation() {

        if (!hasLocationPermission()) {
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

        if (locationManager == null) {
            location.setText(text(
                    "GPS சேவை கிடைக்கவில்லை",
                    "Location service unavailable"
            ));
            return;
        }

        location.setText(text(
                "GPS இடத்தைத் தேடுகிறது...",
                "Finding GPS location..."
        ));

        try {
            List<String> providers =
                    locationManager.getProviders(true);

            boolean requested = false;

            for (String provider : providers) {

                if (!provider.equals(LocationManager.GPS_PROVIDER)
                        && !provider.equals(LocationManager.NETWORK_PROVIDER)) {
                    continue;
                }

                locationManager.requestLocationUpdates(
                        provider,
                        0,
                        0,
                        getGpsListener(),
                        Looper.getMainLooper()
                );

                requested = true;
            }

            if (!requested) {
                location.setText(text(
                        "இடச் சேவையை இயக்கவும்",
                        "Please enable location services"
                ));
                return;
            }

            gpsTimeout = () -> {
                stopGpsUpdates();

                Location last = getLastKnownLocation();

                if (last != null) {
                    saveLocation(
                            last.getLatitude(),
                            last.getLongitude(),
                            text("தற்போதைய GPS இடம்",
                                    "Current GPS location")
                    );
                } else {
                    location.setText(text(
                            "GPS இடம் கிடைக்கவில்லை. நகரத்தைத் தேடவும்.",
                            "GPS unavailable. Please search for a city."
                    ));
                }
            };

            handler.postDelayed(gpsTimeout, 15000);

        } catch (SecurityException e) {
            location.setText(text(
                    "இட அனுமதி மறுக்கப்பட்டது",
                    "Location permission denied"
            ));
        } catch (Exception e) {
            location.setText(text(
                    "இடத்தைப் பெற முடியவில்லை",
                    "Could not get location"
            ));
        }
    }

    private LocationListener getGpsListener() {

        if (gpsListener == null) {
            gpsListener = new LocationListener() {
                @Override
                public void onLocationChanged(Location newLocation) {
                    stopGpsUpdates();

                    saveLocation(
                            newLocation.getLatitude(),
                            newLocation.getLongitude(),
                            text("தற்போதைய GPS இடம்",
                                    "Current GPS location")
                    );
                }
            };
        }

        return gpsListener;
    }

    private Location getLastKnownLocation() {

        if (!hasLocationPermission() || locationManager == null) {
            return null;
        }

        try {
            Location best = null;

            for (String provider : locationManager.getProviders(true)) {
                if (!provider.equals(LocationManager.GPS_PROVIDER)
                        && !provider.equals(LocationManager.NETWORK_PROVIDER)) {
                    continue;
                }

                Location candidate =
                        locationManager.getLastKnownLocation(provider);

                if (candidate != null
                        && (best == null
                        || candidate.getTime() > best.getTime())) {
                    best = candidate;
                }
            }

            return best;

        } catch (SecurityException e) {
            return null;
        }
    }

    private void stopGpsUpdates() {

        if (gpsTimeout != null) {
            handler.removeCallbacks(gpsTimeout);
            gpsTimeout = null;
        }

        if (gpsListener != null && locationManager != null) {
            try {
                locationManager.removeUpdates(gpsListener);
            } catch (SecurityException ignored) {
            }
        }
    }

    private void showCitySearch() {

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint(text(
                "உதா: Jaffna, Sri Lanka",
                "Example: London, United Kingdom"
        ));

        new AlertDialog.Builder(this)
                .setTitle(text("நகரம் அல்லது ஊரைத் தேடுக",
                        "Search city or town"))
                .setView(input)
                .setPositiveButton(text("தேடு", "Search"),
                        (dialog, which) -> {
                            String query = input.getText().toString().trim();

                            if (!query.isEmpty()) {
                                searchCity(query);
                            }
                        })
                .setNegativeButton(text("ரத்து", "Cancel"), null)
                .show();
    }

    private void searchCity(String query) {

        location.setText(text(
                "இடத்தைத் தேடுகிறது...",
                "Searching location..."
        ));

        new Thread(() -> {

            if (!Geocoder.isPresent()) {
                runOnUiThread(() -> location.setText(text(
                        "இந்த சாதனத்தில் முகவரி தேடல் கிடைக்கவில்லை",
                        "Geocoder is unavailable on this device"
                )));
                return;
            }

            try {
                Geocoder geocoder =
                        new Geocoder(this, Locale.getDefault());

                List<Address> results =
                        geocoder.getFromLocationName(query, 5);

                runOnUiThread(() -> showSearchResults(results, query));

            } catch (IOException | IllegalArgumentException e) {
                runOnUiThread(() -> location.setText(text(
                        "இணையம் அல்லது இடத் தேடல் சேவையைச் சரிபார்க்கவும்",
                        "Check your internet connection or location search service"
                )));
            }

        }).start();
    }

    private void showSearchResults(
            List<Address> results,
            String query) {

        if (results == null || results.isEmpty()) {
            location.setText(text(
                    "இடம் கிடைக்கவில்லை. வேறு பெயரை முயற்சிக்கவும்.",
                    "No results. Try another location name."
            ));
            return;
        }

        List<Address> validResults = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (Address address : results) {

            if (!address.hasLatitude() || !address.hasLongitude()) {
                continue;
            }

            String label = getAddressLabel(address);

            validResults.add(address);
            labels.add(label);
        }

        if (validResults.isEmpty()) {
            location.setText(text(
                    "சரியான இட விவரம் கிடைக்கவில்லை",
                    "No valid location details found"
            ));
            return;
        }

        String[] choices = labels.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle(text("இடத்தை உறுதிப்படுத்தவும்",
                        "Select your location"))
                .setItems(choices, (dialog, which) -> {
                    Address selectedAddress = validResults.get(which);

                    saveLocation(
                            selectedAddress.getLatitude(),
                            selectedAddress.getLongitude(),
                            labels.get(which)
                    );
                })
                .setNegativeButton(text("ரத்து", "Cancel"), null)
                .show();
    }

    private String getAddressLabel(Address address) {

        StringBuilder label = new StringBuilder();

        for (int i = 0; i <= address.getMaxAddressLineIndex(); i++) {
            String line = address.getAddressLine(i);

            if (line != null && !line.isEmpty()) {
                if (label.length() > 0) {
                    label.append(", ");
                }
                label.append(line);
            }
        }

        if (label.length() == 0) {
            return address.getLocality() != null
                    ? address.getLocality()
                    : "Selected location";
        }

        return label.toString();
    }

    private void saveLocation(
        double latitude,
        double longitude,
        String label) {

    lat = latitude;
    lon = longitude;

    // Save the detected location permanently
    locationStore.save(lat, lon, label);

    // Update the dashboard
    location.setText(label);
    render();

    // Refresh the home-screen widget
    NaalkatiWidget.updateAll(this);
}

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] results) {

        super.onRequestPermissionsResult(
                requestCode, permissions, results);

        if (requestCode == LOCATION_REQ) {

            if (hasLocationPermission()) {
                requestGpsLocation();
            } else {
                location.setText(text(
                        "இட அனுமதி மறுக்கப்பட்டது",
                        "Location permission denied"
                ));
            }
        }
    }

    @Override
    protected void onDestroy() {
        stopGpsUpdates();
        super.onDestroy();
    }

    private void render() {

        Locale locale = currentLocale();

        ZoneId zone = ZoneId.systemDefault();

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("d MMMM uuuu", locale);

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
                "முந்தைய நாள்", "Previous day"));

        nextDay.setContentDescription(text(
                "அடுத்த நாள்", "Next day"));

        languageButton.setText(text("ENGLISH", "தமிழ்"));
        locationButton.setText(text("இடத்தை மாற்றுக", "Change location"));

        if (locationStore.hasSavedLocation()) {
            location.setText(locationStore.getLabel());
        } else {
            location.setText(text(
                    "இடத்தைத் தேர்ந்தெடுக்கவும்",
                    "Select a location"
            ));
        }

        SolarCalculator.DayTimes t =
                SolarCalculator.calculate(selected, lat, lon, zone);

        tile(R.id.sunriseTile,
                text("சூரிய உதயம்", "Sunrise"), t.sunrise);

        tile(R.id.sunsetTile,
                text("சூரிய அஸ்தமனம்", "Sunset"), t.sunset);

        tile(R.id.rahuTile,
                text("ராகு காலம்", "Rahu Kalam"), t.rahu);

        tile(R.id.yamaTile,
                text("எமகண்டம்", "Yamagandam"), t.yama);

        tile(R.id.kuligaiTile,
                text("குளிகை", "Kuligai"), t.kuligai);

        tile(R.id.nallaTile,
                text("நல்ல நேரம்", "Nalla Neram"),
                text("சரிபார்க்கப்படவில்லை", "Not verified"));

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

        TextView titleView = view.findViewById(R.id.tileTitle);
        TextView valueView = view.findViewById(R.id.tileValue);

        titleView.setText(title);
        valueView.setText(value);
    }
}
