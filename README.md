# Naalkati (நாள்காட்டி) — Android starter project

This ZIP is a **starter implementation**, not a completed or accuracy-certified release.

## Included in this source package
- Native Android Java project structure (Android Gradle Plugin 8.7.3, compile SDK 35).
- Navy/antique-gold dashboard and compact home-screen widget layouts.
- Date navigation.
- Device time-zone usage.
- Location permission request and last-known location attempt.
- Approximate sunrise/sunset and weekday Rahu Kalam, Yamagandam and Kuligai calculation scaffolding.
- Explicit unavailable/not-verified states for Nalla Neram and holiday data.
- No weather panel, brass lamp, Tithi, Nakshatra, Yoga, Karana or Rasi fields.

## Not yet implemented / must not be represented as complete
1. A verified Thirukanitha Panchangam engine/data provider.
2. Verified Nalla Neram data source and rules.
3. Worldwide public-holiday provider with country/region mapping and source attribution.
4. Tamil festival dataset.
5. Manual location picker and reverse-geocoded place name.
6. Accurate current GPS fix lifecycle and persisted shared location.
7. Widget tap-to-open, robust update scheduling, boot/time-zone/date-change refresh.
8. Notification categories, scheduling, user preferences and notification permission flow.
9. Full 100-year calendar UI and range enforcement (date stepping currently has no boundary).
10. Offline database/cache and online refresh/sync.
11. Production astronomical validation, polar-region handling and daylight-saving/date-boundary tests.
12. Release signing configuration, emulator/device tests and screenshots.

## Important accuracy warning
The included SolarCalculator is a simplified approximation for UI scaffolding. It is not a verified Thirukanitha implementation and must be checked against a trusted reference before use for religious timing decisions. Nalla Neram is intentionally shown as unverified rather than fabricated. The fallback coordinates in this prototype are Kilinochchi, Sri Lanka; they are not a GPS reading.

## Build
Open this folder in Android Studio (JDK 17 recommended), allow Gradle sync, then run:
- `:app:assembleDebug`

The generated APK should appear at:
`app/build/outputs/apk/debug/app-debug.apk`

A Gradle wrapper JAR is not included in this initial source package. Android Studio can sync using an installed Gradle distribution; alternatively generate wrapper files from Android Studio/Gradle before using command-line builds.

## Next engineering milestones
Connect and validate the astronomical/Panchangam provider first; then implement worldwide holiday and festival sources, persistent location, notification preferences, offline storage, widget lifecycle, and automated tests. Do not publish this starter build as an accurate Panchangam calendar.
