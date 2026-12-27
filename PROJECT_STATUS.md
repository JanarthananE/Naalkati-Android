# Naalkati implementation status

Status checked: 27 December 2026. This branch is a development build, not a production release.

| Requirement | Status |
|---|---|
| Dashboard | Full five Panchang limbs, Moon Rasi, sunrise/sunset, Rahu/Yamagandam/Gulika, Gowri day windows, holiday and festival text are integrated; visual review on device remains |
| Home-screen widget | Live five-limb summary, sunrise/sunset, Gowri Nalla Neram, Rahu/Yamagandam/Kuligai, holiday/festival text; OnePlus launcher verification remains |
| Tamil/English | Dashboard labels and Panchang limb names have Tamil/English paths; full app-wide translation and localized festival/public-holiday names remain |
| Date navigation | 50 years past and 50 years ahead implemented and unit-tested |
| Automatic GPS location | Existing permission, cached-location and active update flow retained unchanged; device verification remains |
| Panchang astronomy | Offline Java panchang 5.7.0 engine, Lahiri ayanamsa, Amanta lunar month; coordinates and IANA timezone supplied per day |
| Five angas and Rasi | Sunrise Tithi, Nakshatra, Yoga, Karana and Moon Rasi integrated |
| Nalla Neram | Daytime Gowri Panchangam auspicious slots displayed as Nalla Neram; independent Jaffna almanac validation remains |
| Thirukanitha | Not certified. The library documents its Thirukanitham ayanamsa offset as lacking an independent source; app uses Lahiri rather than presenting unverified Thirukanitham as verified |
| Tamil festivals / special days | Tamil Nadu regional festival rules integrated from the engine; displayed only for 2002–2040, the documented reference-data span. Not a Sri Lanka/Jaffna-specific verified festival calendar; selectable major, lunar, monthly and Sankranti categories filter the dashboard, widget and alerts |
| Public holidays | Nager.Date v4 connected to dashboard/widget with offline cache; detected country plus user-selectable country override; provider coverage is country/first-level subdivision, not district/city |
| Notifications | Separate public-holiday and Tamil-festival toggles; category filters; daily inexact 7:00 AM reminder; reschedules after reboot, date, clock and timezone changes; Android 13+ permission feedback; shared notification channel, tap-to-open action and in-app test-notification button. OnePlus delivery/battery-policy verification remains |
| Offline support | Panchang engine runs offline; previously downloaded public holidays are cached. Future holiday years require a connection to populate the cache |
| Automated tests | Date-range, holiday parsing/country-code, Jaffna five-limb Panchang, Tamil labels and solar timing tests; latest notification changes require CI verification |
| APK build / device test | Notification-enhanced build is awaiting CI; OnePlus Nord 4 / Android 16 real-device notification and widget testing remains |

## Accuracy and scope notes

- The Panchang engine uses Lahiri ayanamsa. Its documented Thirukanitham offset is not independently sourced; do not label these calculations verified Thirukanitha.
- Gowri windows are engine-derived and need comparison against a trusted Jaffna almanac before being marketed as independently verified Nalla Neram.
- Festival rules use the Tamil Nadu regional rule set and are displayed only for 2002–2040; Sri Lankan local observances may differ.
- Public-holiday coverage depends on Nager.Date country/subdivision data; it is not a complete district/city-level worldwide calendar.
- GPS detection code has intentionally been left unchanged.
- The `main` branch remains untouched. Review and merge the development pull request only after validation.
