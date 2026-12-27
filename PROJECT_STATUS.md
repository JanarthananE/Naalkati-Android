# Naalkati implementation status

Status checked: 27 December 2026. This branch is a development build, not a production release.

| Requirement | Status |
|---|---|
| Dashboard visual foundation | Implemented starter UI; device-size review still required |
| Home-screen widget | Visual foundation exists; data integration and device verification remain |
| Tamil/English toggle | Basic labels only; full translation remains |
| Date navigation | 50-year past/future bounds implemented and unit-tested |
| Automatic GPS location | Existing permission, cached-location and active update flow retained unchanged; device verification remains |
| Sunrise/sunset | Meeus-based engine available for Panchang calculations; Rahu/Yama/Kuligai still use the existing solar approximation pending cross-validation |
| Rahu/Yamagandam/Kuligai | Derived from approximate solar times; validation remains |
| Tithi | Sunrise-based Tithi integrated using tithi-engine 5.0.0 (Swiss-Ephemeris-validated city corrections; Meeus fallback for unsupported coordinates); other limbs not implemented |
| Verified Nalla Neram | Not implemented; correctly marked unverified |
| Public holiday provider | Nager.Date v4 fetch/parse/cache adapter connected to dashboard and widget; country auto-detected from Geocoder with a user-selectable country override; subdivisions/district coverage remains provider-limited |
| Holiday coverage | Provider reports country and first-level subdivision coverage; lower-level district/city holidays are not supplied |
| Tamil festivals / special-day categories | Not implemented |
| Notifications | Optional public-holiday notification checkbox; daily inexact 7:00 AM schedule and boot/timezone rescheduling added; notification text follows Tamil/English setting; special-day category alerts remain pending |
| Offline support | Cached public holidays are shown on dashboard/widget and used for notifications offline; broader Panchangam/festival sync remains |
| Widget live Panchangam data | Tithi now rendered from shared astronomy engine; other Panchangam values and festival/holiday data remain pending |
| Automated tests | Date-range, holiday parsing/country-code, and Jaffna-coordinate Tithi and sunrise/segment tests added; latest CI build pending |
| APK build / device test | CI build pending; no OnePlus Nord 4 device verification |

## Important accuracy notes

- Do not describe approximate solar calculations as verified Thirukanitha data.
- Do not display Nalla Neram as verified until its source and calculations are validated.
- Public-holiday availability depends on the provider and the selected country/subdivision; it is not a complete district/city-level worldwide calendar.
- Automatic GPS code has intentionally been left unchanged in this work.
- The `main` branch remains untouched. Review and merge the development pull request only after validation.
