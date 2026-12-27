
package com.naalkati.android;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.provider.Settings;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.view.View;

import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.TreeSet;
import java.util.Locale;

public class MainActivity extends Activity {

    private LocalDate selected = LocalDate.now();
    private LocalDate lastToday = LocalDate.now();

    private double lat = 0;
    private double lon = 0;

    private boolean english = false;

    private TextView dateText, weekday, location;
    private TextView specialDay, sourceStatus;
    private TextView panchangDetails;
    private PublicHolidayRepository holidayRepository;
    private List<PublicHoliday> loadedHolidays = new ArrayList<>();
    private String holidayCountry;
    private int holidayYearLoaded = -1;
    private TextView sectionTitle, calendarHint;

    private Button prevDay, nextDay;
    private CheckBox holidayNotifications, festivalNotifications;
    private CheckBox categoryMajor, categoryLunar, categoryMonthly, categorySankranti;
    private Button languageButton, locationButton, holidayCountryButton, holidayRegionButton, notificationTestButton;
    private static final int NOTIFICATION_TEST_REQ = 79;

    private static final int LOCATION_REQ = 42;
    private static final long LOCATION_TIMEOUT = 20000;
    private static final long MAX_CACHE_AGE = 10 * 60 * 1000;

    private final Locale tamilLocale = new Locale("ta", "IN");

    private LocationStore locationStore;
    private LocationManager locationManager;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private LocationListener gpsListener;
    private Runnable gpsTimeout;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        setContentView(R.layout.activity_main);

        locationStore = new LocationStore(this);
        holidayRepository = new PublicHolidayRepository(this);
        holidayCountry = locationStore.getCountryCode();
        if (holidayCountry == null) holidayCountry = Locale.getDefault().getCountry();
        english = locationStore.isEnglish();

        locationManager = (LocationManager)
                getSystemService(LOCATION_SERVICE);

        dateText = findViewById(R.id.dateText);
        weekday = findViewById(R.id.weekday);
        location = findViewById(R.id.location);

        specialDay = findViewById(R.id.specialDay);
        sourceStatus = findViewById(R.id.sourceStatus);
        panchangDetails = findViewById(R.id.panchangDetails);

        sectionTitle = findViewById(R.id.sectionTitle);
        calendarHint = findViewById(R.id.calendarHint);

        prevDay = findViewById(R.id.prevDay);
        nextDay = findViewById(R.id.nextDay);

        languageButton = findViewById(R.id.languageButton);
        locationButton = findViewById(R.id.locationButton);
        holidayCountryButton = findViewById(R.id.holidayCountryButton);
        holidayCountryButton.setOnClickListener(v -> showHolidayCountryPicker());
        holidayRegionButton = findViewById(R.id.holidayRegionButton);
        holidayRegionButton.setOnClickListener(v -> showHolidayRegionPicker());
        notificationTestButton = findViewById(R.id.notificationTestButton);
        notificationTestButton.setOnClickListener(v -> testNotifications());
        categoryMajor = findViewById(R.id.categoryMajor);
        categoryLunar = findViewById(R.id.categoryLunar);
        categoryMonthly = findViewById(R.id.categoryMonthly);
        categorySankranti = findViewById(R.id.categorySankranti);
        bindFestivalCategory(categoryMajor, "major");
        bindFestivalCategory(categoryLunar, "lunar");
        bindFestivalCategory(categoryMonthly, "monthly");
        bindFestivalCategory(categorySankranti, "sankranti");
        holidayNotifications = findViewById(R.id.holidayNotifications);
        festivalNotifications = findViewById(R.id.festivalNotifications);
        festivalNotifications.setChecked(locationStore.areFestivalNotificationsEnabled());
        festivalNotifications.setOnCheckedChangeListener((button, enabled) -> {
            locationStore.setFestivalNotificationsEnabled(enabled);
            if (enabled) {
                if (android.os.Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 78);
                }
                HolidayNotificationReceiver.schedule(this);
            } else if (!locationStore.areHolidayNotificationsEnabled()) {
                HolidayNotificationReceiver.cancel(this);
            }
        });
        holidayNotifications.setChecked(locationStore.areHolidayNotificationsEnabled());
        holidayNotifications.setOnCheckedChangeListener((button, enabled) -> {
            locationStore.setHolidayNotificationsEnabled(enabled);
            if (enabled) {
                if (android.os.Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 77);
                }
                HolidayNotificationReceiver.schedule(this);
            } else if (!locationStore.areFestivalNotificationsEnabled()) {
                HolidayNotificationReceiver.cancel(this);
            }
        });
        if (locationStore.areHolidayNotificationsEnabled() || locationStore.areFestivalNotificationsEnabled()) HolidayNotificationReceiver.schedule(this);

        if (locationStore.hasSavedLocation()) {
            lat = locationStore.getLatitude();
            lon = locationStore.getLongitude();
        }

        prevDay.setOnClickListener(v -> {
            if (CalendarDateRange.canMove(selected, -1, LocalDate.now())) {
                selected = selected.minusDays(1);
                render();
            }
        });

        nextDay.setOnClickListener(v -> {
            if (CalendarDateRange.canMove(selected, 1, LocalDate.now())) {
                selected = selected.plusDays(1);
                render();
            }
        });

        languageButton.setOnClickListener(v -> {
            english = !english;
            locationStore.saveLanguage(english);
            render();
            NaalkatiWidget.updateAll(this);
        });

        // Button now retries automatic GPS detection.
        locationButton.setOnClickListener(v ->
                requestGpsLocation());

        render();
        loadPublicHolidays(selected.getYear());
    }

    @Override
    protected void onResume() {
        super.onResume();
        LocalDate today = LocalDate.now();
        if (selected.equals(lastToday)) selected = today;
        lastToday = today;
        render();
        requestGpsLocation();
    }

    @Override
    protected void onPause() {
        stopGpsUpdates();
        super.onPause();
    }

    private Locale currentLocale() {
        return english ? Locale.ENGLISH : tamilLocale;
    }

    private String text(String tamil, String englishText) {
        return english ? englishText : tamil;
    }

    private boolean hasLocationPermission() {

        return ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestGpsLocation() {

        if (!hasLocationPermission()) {

            location.setText(text(
                    "இட அனுமதி கோரப்படுகிறது...",
                    "Requesting location permission..."
            ));

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_REQ
            );

            return;
        }

        if (locationManager == null) {
            showLocationError();
            return;
        }

        location.setText(text(
                "உங்கள் தற்போதைய இடத்தைக் கண்டறிகிறது...",
                "Detecting your current location..."
        ));

        try {

            Location last = getLastKnownLocation();

            if (last != null) {

                long age = System.currentTimeMillis()
                        - last.getTime();

                // Use a recent cached location immediately.
                if (age >= 0 && age < MAX_CACHE_AGE) {

                    saveLocation(
                            last.getLatitude(),
                            last.getLongitude()
                    );

                    return;
                }
            }

            List<String> providers =
                    locationManager.getProviders(true);

            boolean requested = false;

            for (String provider : providers) {

                if (!provider.equals(
                        LocationManager.GPS_PROVIDER)
                        && !provider.equals(
                        LocationManager.NETWORK_PROVIDER)) {
                    continue;
                }

                try {
                    locationManager.requestLocationUpdates(
                            provider,
                            1000,
                            0,
                            getGpsListener(),
                            Looper.getMainLooper()
                    );

                    requested = true;

                } catch (SecurityException ignored) {
                } catch (IllegalArgumentException ignored) {
                }
            }

            if (!requested) {
                showLocationError();
                return;
            }

            gpsTimeout = () -> {

                stopGpsUpdates();

                Location fallback = getLastKnownLocation();

                if (fallback != null) {

                    saveLocation(
                            fallback.getLatitude(),
                            fallback.getLongitude()
                    );

                } else {
                    showLocationError();
                }
            };

            handler.postDelayed(
                    gpsTimeout,
                    LOCATION_TIMEOUT
            );

        } catch (SecurityException e) {
            showLocationError();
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
                            newLocation.getLongitude()
                    );
                }
            };
        }

        return gpsListener;
    }

    private Location getLastKnownLocation() {

        if (!hasLocationPermission()
                || locationManager == null) {
            return null;
        }

        try {

            Location best = null;

            for (String provider :
                    locationManager.getProviders(true)) {

                if (!provider.equals(
                        LocationManager.GPS_PROVIDER)
                        && !provider.equals(
                        LocationManager.NETWORK_PROVIDER)) {
                    continue;
                }

                Location candidate =
                        locationManager.getLastKnownLocation(
                                provider);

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

    private void saveLocation(
            double latitude,
            double longitude) {

        lat = latitude;
        lon = longitude;

        String label = String.format(
                Locale.US,
                "%.4f, %.4f",
                latitude,
                longitude
        );

        // Save coordinates immediately.
        locationStore.save(lat, lon, label);

        location.setText(label);

        render();

        NaalkatiWidget.updateAll(this);

        // Resolve the city/town name in the background.
        resolveLocationName(latitude, longitude);
    }

    private void resolveLocationName(
            double latitude,
            double longitude) {

        if (!Geocoder.isPresent()) {
            return;
        }

        new Thread(() -> {

            String label = null;
            String resolvedCountry = null;

            try {

                Geocoder geocoder =
                        new Geocoder(this, Locale.getDefault());

                List<Address> addresses =
                        geocoder.getFromLocation(
                                latitude,
                                longitude,
                                1
                        );

                if (addresses != null && !addresses.isEmpty()) {

                    Address address = addresses.get(0);
                    resolvedCountry = address.getCountryCode();

                    if (address.getLocality() != null) {
                        label = address.getLocality();

                    } else if (address.getSubAdminArea() != null) {
                        label = address.getSubAdminArea();

                    } else if (address.getAdminArea() != null) {
                        label = address.getAdminArea();
                    }
                }

            } catch (IOException | IllegalArgumentException ignored) {
            }

            if (label != null && !label.trim().isEmpty()) {

                final String finalLabel = label;
                final String finalCountryCode = resolvedCountry;

                runOnUiThread(() -> {

                    locationStore.save(
                            latitude,
                            longitude,
                            finalLabel
                    );

                    location.setText(finalLabel);
                    if (finalCountryCode != null && finalCountryCode.matches("(?i)[a-z]{2}")) {
                        locationStore.saveCountryCode(finalCountryCode);
                        if (!locationStore.isHolidayCountryOverridden()) {
                            holidayCountry = finalCountryCode.toUpperCase(Locale.ROOT);
                            holidayYearLoaded = -1;
                            loadPublicHolidays(selected.getYear());
                        }
                    }
                    NaalkatiWidget.updateAll(this);
                });
            }

        }).start();
    }

    private void showLocationError() {

        location.setText(text(
                "இடம் கிடைக்கவில்லை. சாதனத்தின் Location சேவையை இயக்கவும்.",
                "Location unavailable. Please enable device location services."
        ));

        if (locationStore.hasSavedLocation()) {
            lat = locationStore.getLatitude();
            lon = locationStore.getLongitude();
        }

        render();
    }

    private void stopGpsUpdates() {

        if (gpsTimeout != null) {
            handler.removeCallbacks(gpsTimeout);
            gpsTimeout = null;
        }

        if (gpsListener != null
                && locationManager != null) {

            try {
                locationManager.removeUpdates(gpsListener);
            } catch (SecurityException ignored) {
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] results) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                results
        );

        if (requestCode == LOCATION_REQ) {
            if (hasLocationPermission()) {
                requestGpsLocation();
            } else {
                location.setText(text(
                        "இட அனுமதி வழங்கப்படவில்லை",
                        "Location permission was not granted"
                ));
            }
        } else if (requestCode == 77 || requestCode == 78) {
            boolean granted = results.length > 0
                    && results[0] == PackageManager.PERMISSION_GRANTED;
            android.widget.Toast.makeText(this,
                    granted
                            ? text("அறிவிப்பு அனுமதி வழங்கப்பட்டது", "Notification permission granted")
                            : text("அறிவிப்புகள் அனுமதிக்கப்படவில்லை. அமைப்புகளில் இயக்கவும்.",
                                   "Notifications are blocked. Enable them in Android settings."),
                    android.widget.Toast.LENGTH_LONG).show();
        } else if (requestCode == NOTIFICATION_TEST_REQ) {
            boolean granted = results.length > 0
                    && results[0] == PackageManager.PERMISSION_GRANTED;
            if (granted) postTestNotification();
            else android.widget.Toast.makeText(this,
                    text("சோதனை அறிவிப்புக்கு அனுமதி தேவை", "Notification permission is required for the test"),
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private void testNotifications() {
        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    NOTIFICATION_TEST_REQ);
            return;
        }
        postTestNotification();
    }

    private void postTestNotification() {
        boolean posted = NotificationHelper.show(this,
                text("நாள்காட்டி • சோதனை அறிவிப்பு", "Naalkati • Test notification"),
                text("அறிவிப்புகள் சரியாக செயல்படுகின்றன.", "Notifications are working correctly on this device."),
                7130);
        if (posted) {
            android.widget.Toast.makeText(this,
                    text("சோதனை அறிவிப்பு அனுப்பப்பட்டது", "Test notification sent"),
                    android.widget.Toast.LENGTH_SHORT).show();
        } else {
            android.widget.Toast.makeText(this,
                    text("அறிவிப்புகள் முடக்கப்பட்டுள்ளன. Android அமைப்புகளைத் திறக்கவும்.",
                         "Notifications are disabled. Opening Android notification settings."),
                    android.widget.Toast.LENGTH_LONG).show();
            Intent settings = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            settings.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            startActivity(settings);
        }
    }

    @Override
    protected void onDestroy() {
        stopGpsUpdates();
        super.onDestroy();
    }

    private void showHolidayRegionPicker() {
        TreeSet<String> codes = new TreeSet<>();
        for (PublicHoliday holiday : loadedHolidays) codes.addAll(holiday.subdivisionCodes);
        if (codes.isEmpty()) {
            android.widget.Toast.makeText(this,
                    text("இந்த நாட்டிற்கு வழங்குநர் பகுதி விடுமுறை தரவை வழங்கவில்லை.",
                         "The provider has no subdivision holiday data for this country."),
                    android.widget.Toast.LENGTH_LONG).show();
            return;
        }
        List<String> options = new ArrayList<>();
        options.add(text("அனைத்து பகுதிகளும்", "All regions"));
        options.addAll(codes);
        String[] labels = options.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle(text("விடுமுறைப் பகுதி", "Holiday region"))
                .setItems(labels, (dialog, which) -> {
                    locationStore.saveSelectedSubdivision(which == 0 ? null : options.get(which));
                    render();
                    NaalkatiWidget.updateAll(this);
                })
                .setNegativeButton(text("ரத்து", "Cancel"), null)
                .show();
    }

    private void bindFestivalCategory(CheckBox box, String key) {
        box.setChecked(locationStore.isFestivalCategoryEnabled(key));
        box.setOnCheckedChangeListener((button, enabled) -> {
            locationStore.setFestivalCategoryEnabled(key, enabled);
            render();
            NaalkatiWidget.updateAll(this);
        });
    }

    private void showHolidayCountryPicker() {
        String[] codes = Locale.getISOCountries();
        Arrays.sort(codes, Comparator.comparing(code -> new Locale("", code).getDisplayCountry(currentLocale())));
        String[] names = new String[codes.length];
        for (int i = 0; i < codes.length; i++) names[i] = new Locale("", codes[i]).getDisplayCountry(currentLocale());
        new AlertDialog.Builder(this)
                .setTitle(text("பொது விடுமுறை நாடு", "Public holiday country"))
                .setItems(names, (dialog, which) -> {
                    holidayCountry = codes[which];
                    locationStore.saveSelectedHolidayCountryCode(holidayCountry);
                    locationStore.saveSelectedSubdivision(null);
                    holidayYearLoaded = -1;
                    loadedHolidays.clear();
                    loadPublicHolidays(selected.getYear());
                    render();
                })
                .setNegativeButton(text("ரத்து", "Cancel"), null)
                .show();
    }

    private void loadPublicHolidays(int year) {
        if (holidayRepository == null || holidayCountry == null || !holidayCountry.matches("(?i)[a-z]{2}")) return;
        if (holidayYearLoaded == year) return;
        holidayYearLoaded = year;
        holidayRepository.load(holidayCountry, year, (items, fromCache, error) -> {
            loadedHolidays = new ArrayList<>(items);
            render();
            NaalkatiWidget.updateAll(this);
        });
    }

    private void render() {

        loadPublicHolidays(selected.getYear());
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

        languageButton.setText(
                text("ENGLISH", "தமிழ்")
        );

        locationButton.setText(text(
                "இடத்தைப் புதுப்பிக்கவும்",
                "Refresh location"
        ));

        SolarCalculator.DayTimes dailyTimes = null;
        if (locationStore.hasSavedLocation()) {

            location.setText(locationStore.getLabel());

            lat = locationStore.getLatitude();
            lon = locationStore.getLongitude();

            dailyTimes = SolarCalculator.calculate(selected, lat, lon, zone, locale);
            SolarCalculator.DayTimes times = dailyTimes;

            tile(R.id.sunriseTile,
                    text("சூரிய உதயம்", "Sunrise"),
                    times.sunrise);

            tile(R.id.sunsetTile,
                    text("சூரிய அஸ்தமனம்", "Sunset"),
                    times.sunset);

            tile(R.id.rahuTile,
                    text("ராகு காலம்", "Rahu Kalam"),
                    times.rahu);

            tile(R.id.yamaTile,
                    text("எமகண்டம்", "Yamagandam"),
                    times.yama);

            tile(R.id.kuligaiTile,
                    text("குளிகை", "Kuligai"),
                    times.kuligai);

        } else {

            tile(R.id.sunriseTile,
                    text("சூரிய உதயம்", "Sunrise"), "--");

            tile(R.id.sunsetTile,
                    text("சூரிய அஸ்தமனம்", "Sunset"), "--");

            tile(R.id.rahuTile,
                    text("ராகு காலம்", "Rahu Kalam"), "--");

            tile(R.id.yamaTile,
                    text("எமகண்டம்", "Yamagandam"), "--");

            tile(R.id.kuligaiTile,
                    text("குளிகை", "Kuligai"), "--");
        }

        tile(R.id.nallaTile, text("நல்ல நேரம் (கௌரி)", "Nalla Neram (Gowri)"),
                dailyTimes == null ? "—" : dailyTimes.nallaNeram);

        if (dailyTimes != null) {
            panchangDetails.setText(text("திதி: ", "Tithi: ") + dailyTimes.tithi
                    + "\n" + text("நட்சத்திரம்: ", "Nakshatra: ") + dailyTimes.nakshatra
                    + "\n" + text("யோகம்: ", "Yoga: ") + dailyTimes.yoga
                    + "\n" + text("கரணம்: ", "Karana: ") + dailyTimes.karana
                    + "\n" + text("ராசி: ", "Rasi: ") + dailyTimes.rasi);
        } else {
            panchangDetails.setText(text("பஞ்சாங்கம்: இடத் தகவல் தேவை", "Panchang: waiting for location"));
        }
        String holidayName = null;
        for (PublicHoliday holiday : loadedHolidays) {
            boolean regionMatch = locationStore.getSelectedSubdivision() == null
                    || holiday.national || holiday.subdivisionCodes.contains(locationStore.getSelectedSubdivision());
            if (selected.toString().equals(holiday.date) && regionMatch) { holidayName = holiday.name; break; }
        }
        List<String> specialItems = new ArrayList<>();
        if (holidayName != null) specialItems.add(text("பொது விடுமுறை: ", "Public holiday: ") + holidayName);
        if (dailyTimes != null && !dailyTimes.festivals.isEmpty()) {
            List<String> visibleFestivals = new ArrayList<>();
            for (int i = 0; i < dailyTimes.festivals.size(); i++) {
                String type = i < dailyTimes.festivalTypes.size() ? dailyTimes.festivalTypes.get(i) : null;
                if (FestivalCategories.isEnabled(locationStore, type)) visibleFestivals.add(dailyTimes.festivals.get(i));
            }
            if (!visibleFestivals.isEmpty()) specialItems.add(text("திருநாள்: ", "Festival: ") + String.join(", ", visibleFestivals));
        }
        specialDay.setText(specialItems.isEmpty()
                ? text("இந்த தேதிக்கு பொது விடுமுறை அல்லது திருநாள் பட்டியலிடப்படவில்லை",
                       "No public holiday or festival is listed for this date")
                : android.text.TextUtils.join("\n", specialItems));

        sourceStatus.setText(text(
                "முழு பஞ்சாங்கம் லஹிரி அயனாம்சத்தில் கணக்கிடப்படுகிறது. திருக்கணிதம் அயனாம்சத்தின் வெளிப்புற சரிபார்ப்பு தேவை; கௌரி நேரங்கள் கணக்கீட்டு அடிப்படையிலானவை.",
                "Full Panchang is calculated with Lahiri ayanamsa. The Thirukanitham offset still needs independent verification; Gowri timings are engine-derived."
        ));
        prevDay.setEnabled(CalendarDateRange.canMove(selected, -1, LocalDate.now()));
        nextDay.setEnabled(CalendarDateRange.canMove(selected, 1, LocalDate.now()));

        holidayNotifications.setText(text("பொது விடுமுறை அறிவிப்புகள்", "Public holiday notifications"));
        festivalNotifications.setText(text("தமிழ் திருநாள் அறிவிப்புகள்", "Tamil festival notifications"));
        notificationTestButton.setText(text("அறிவிப்பைச் சோதிக்கவும்", "Send test notification"));
        categoryMajor.setText(text("முக்கிய திருவிழாக்கள்", "Major festivals"));
        categoryLunar.setText(text("ஏகாதசி / பிரதோஷம்", "Ekadashi / Pradosham"));
        categoryMonthly.setText(text("மாதாந்திர திருநாட்கள்", "Monthly observances"));
        categorySankranti.setText(text("சங்கராந்தி நாட்கள்", "Sankranti days"));
        String countryName = holidayCountry == null ? text("தெரியவில்லை", "Unknown")
                : new Locale("", holidayCountry).getDisplayCountry(locale);
        holidayCountryButton.setText(text("விடுமுறை நாடு: ", "Holiday country: ") + countryName);
        String subdivision = locationStore.getSelectedSubdivision();
        holidayRegionButton.setText(text("விடுமுறைப் பகுதி: ", "Holiday region: ")
                + (subdivision == null ? text("அனைத்தும்", "All") : subdivision));

        calendarHint.setText(text(
                "தேதியை மாற்ற இடது அல்லது வலது அம்புகளைப் பயன்படுத்தவும். கடந்த 50 ஆண்டுகள் மற்றும் அடுத்த 50 ஆண்டுகள்.",
                "Use the arrows to browse dates. 50 years in the past and 50 years ahead."
        ));
    }

    private void tile(
            int id,
            String title,
            String value) {

        View view = findViewById(id);

        TextView titleView =
                view.findViewById(R.id.tileTitle);

        TextView valueView =
                view.findViewById(R.id.tileValue);

        titleView.setText(title);
        valueView.setText(value);
    }
}
