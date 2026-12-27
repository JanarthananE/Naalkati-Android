# Naalkati implementation status

Status checked: 27 December 2026. This branch is a development build, not a production release.

| Requirement | Status |
|---|---|
| Dashboard visual foundation | Implemented starter UI; device-size review still required |
| Home-screen widget | Visual foundation exists; data integration and device verification remain |
| Tamil/English toggle | Basic labels only; full translation remains |
| Date navigation | 50-year past/future bounds implemented and unit-tested |
| Automatic GPS location | Existing permission, cached-location and active update flow retained unchanged; device verification remains |
| Sunrise/sunset | Approximation only; not certified |
| Rahu/Yamagandam/Kuligai | Derived from approximate solar times; validation remains |
| Thirukanitha Panchangam (Tithi/Nakshatra/Yoga/Karana/Rasi) | Not implemented; no values are fabricated |
| Verified Nalla Neram | Not implemented; correctly marked unverified |
| Public holiday provider | Nager.Date v4 fetch/parse/cache adapter added; not yet connected to dashboard, country selection or notifications |
| Holiday coverage | Provider reports country and first-level subdivision coverage; lower-level district/city holidays are not supplied |
| Tamil festivals / special-day categories | Not implemented |
| Notifications | Permission declared; scheduling and preferences not implemented |
| Offline support | Public holiday response cache added; broader offline data/sync remains |
| Widget live Panchangam data | Not implemented |
| Automated tests | Date-range and holiday parsing/country-code tests added; latest CI run pending |
| APK build / device test | CI build pending; no OnePlus Nord 4 device verification |

## Important accuracy notes

- Do not describe approximate solar calculations as verified Thirukanitha data.
- Do not display Nalla Neram as verified until its source and calculations are validated.
- Public-holiday availability depends on the provider and the selected country/subdivision; it is not a complete district/city-level worldwide calendar.
- Automatic GPS code has intentionally been left unchanged in this work.
- The `main` branch remains untouched. Review and merge the development pull request only after validation.
