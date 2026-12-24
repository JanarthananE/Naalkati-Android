package com.naalkati.android;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.view.View;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MainActivity extends Activity {
    private LocalDate selected = LocalDate.now();
    private double lat = 9.67, lon = 80.02; // transparent fallback only; not treated as GPS fix
    private boolean english = false;
    private TextView dateText, weekday, location, specialDay, sourceStatus;
    private static final int LOCATION_REQ = 42;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        dateText=findViewById(R.id.dateText); weekday=findViewById(R.id.weekday);
        location=findViewById(R.id.location); specialDay=findViewById(R.id.specialDay);
        sourceStatus=findViewById(R.id.sourceStatus);
        findViewById(R.id.prevDay).setOnClickListener(v -> { selected=selected.minusDays(1); render(); });
        findViewById(R.id.nextDay).setOnClickListener(v -> { selected=selected.plusDays(1); render(); });
        findViewById(R.id.languageButton).setOnClickListener(v -> { english=!english; render(); });
        findViewById(R.id.locationButton).setOnClickListener(v -> requestLocation());
        render(); requestLocation();
    }

    private void requestLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_REQ);
            location.setText(english ? "Location permission needed; using Kilinochchi fallback" : "இட அனுமதி தேவை; தற்காலிக இடம்: கிளிநொச்சி");
            return;
        }
        try {
            LocationManager lm=(LocationManager)getSystemService(LOCATION_SERVICE);
            Location l=lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (l==null) l=lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (l!=null) { lat=l.getLatitude(); lon=l.getLongitude(); }
            location.setText(String.format(Locale.getDefault(), "GPS: %.4f, %.4f • %s", lat, lon, ZoneId.systemDefault()));
            render();
        } catch (Exception e) {
            location.setText(english ? "Location unavailable" : "இடம் கிடைக்கவில்லை");
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode==LOCATION_REQ) {
            if (results.length>0 && results[0]==PackageManager.PERMISSION_GRANTED) requestLocation();
            else location.setText(english ? "Permission denied; set location manually (manual picker pending)" : "அனுமதி மறுக்கப்பட்டது; தற்காலிக இடம் பயன்படுத்தப்படுகிறது");
        }
    }

    private void render() {
        ZoneId zone=ZoneId.systemDefault();
        DateTimeFormatter df=DateTimeFormatter.ofPattern(english ? "d MMMM yyyy" : "d MMMM uuuu", english ? Locale.ENGLISH : new Locale("ta","IN"));
        dateText.setText(selected.format(df));
        weekday.setText(selected.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL,
                english ? Locale.ENGLISH : new Locale("ta","IN")));
        SolarCalculator.DayTimes t=SolarCalculator.calculate(selected,lat,lon,zone);
        tile(R.id.sunriseTile, english?"Sunrise":"சூரிய உதயம்", t.sunrise);
        tile(R.id.sunsetTile, english?"Sunset":"சூரிய அஸ்தமனம்", t.sunset);
        tile(R.id.rahuTile, english?"Rahu Kalam":"ராகு காலம்", t.rahu);
        tile(R.id.yamaTile, english?"Yamagandam":"எமகண்டம்", t.yama);
        tile(R.id.kuligaiTile, english?"Kuligai":"குளிகை", t.kuligai);
        tile(R.id.nallaTile, english?"Nalla Neram":"நல்ல நேரம்", english?"Not verified":"சரிபார்க்கப்படவில்லை");
        specialDay.setText(english ? "Special day / holiday: source not connected" : "சிறப்பு நாள் / விடுமுறை: தரவு மூலம் இணைக்கப்படவில்லை");
        sourceStatus.setText(english ?
                "Thirukanitha engine, verified Nalla Neram and worldwide holiday provider are NOT configured in this starter project." :
                "திருக்கணித இயந்திரம், சரிபார்க்கப்பட்ட நல்ல நேரம் மற்றும் உலகளாவிய விடுமுறை தரவு இன்னும் இணைக்கப்படவில்லை.");
    }

    private void tile(int id, String title, String value) {
        View v=findViewById(id);
        ((TextView)v.findViewById(R.id.tileTitle)).setText(title);
        ((TextView)v.findViewById(R.id.tileValue)).setText(value);
    }
}
