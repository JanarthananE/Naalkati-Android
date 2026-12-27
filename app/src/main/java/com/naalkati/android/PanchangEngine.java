package com.naalkati.android;

import io.github.ishankgupta95.panchang.Session;
import io.github.ishankgupta95.panchang.types.GeoLocation;
import io.github.ishankgupta95.panchang.types.Options.AyanamsaType;
import io.github.ishankgupta95.panchang.types.Options.FestivalRegion;
import io.github.ishankgupta95.panchang.types.Options.Language;
import io.github.ishankgupta95.panchang.types.Options.MasaSystem;
import io.github.ishankgupta95.panchang.types.Options.PanchangOptions;
import io.github.ishankgupta95.panchang.types.Timezone;
import io.github.ishankgupta95.panchang.types.Elements.ChoghadiyaQuality;
import io.github.ishankgupta95.panchang.types.Elements.GowriSlot;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Offline full-day Panchang adapter. Uses Lahiri ayanamsa, Amanta month convention
 * and Tamil Nadu festival rules as the nearest published regional set.
 *
 * The library documents Thirukanitham's +66 arc-second offset as lacking an
 * independent source; this adapter deliberately does not label Lahiri output
 * as verified Thirukanitha.
 */
public final class PanchangEngine {
    private static final Session SESSION = new Session();

    private PanchangEngine() { }

    public static final class DailyData {
        public final String sunrise, sunset, rahu, yama, kuligai, nallaNeram;
        public final String tithi, nakshatra, yoga, karana, rasi;
        public final List<String> festivals, festivalTypes;

        DailyData(String sunrise, String sunset, String rahu, String yama, String kuligai,
                  String nallaNeram, String tithi, String nakshatra, String yoga,
                  String karana, String rasi, List<String> festivals, List<String> festivalTypes) {
            this.sunrise = sunrise; this.sunset = sunset; this.rahu = rahu;
            this.yama = yama; this.kuligai = kuligai; this.nallaNeram = nallaNeram;
            this.tithi = tithi; this.nakshatra = nakshatra; this.yoga = yoga;
            this.karana = karana; this.rasi = rasi; this.festivals = festivals; this.festivalTypes = festivalTypes;
        }

        static DailyData unavailable() {
            return new DailyData("--:--", "--:--", "--:--", "--:--", "--:--",
                    "—", "—", "—", "—", "—", "—", Collections.emptyList(), Collections.emptyList());
        }
    }

    public static DailyData calculate(LocalDate date, double latitude, double longitude,
                                       ZoneId zone, Locale locale) {
        Instant localMidnight = date.atStartOfDay(zone).toInstant();
        GeoLocation location = new GeoLocation(latitude, longitude);
        PanchangOptions options = PanchangOptions.of(Timezone.name(zone.getId()))
                .withAyanamsa(AyanamsaType.LAHIRI)
                .withLanguage(Language.EN)
                .withMasaSystem(MasaSystem.AMANTA)
                .withRegion(FestivalRegion.TAMIL_NADU);
        var result = SESSION.dailyPanchang(localMidnight, location, options);
        if (result == null) return DailyData.unavailable();

        String sunrise = time(result.sun().riseLocal(), locale);
        String sunset = time(result.sun().setLocal(), locale);
        String rahu = range(result.inauspicious().rahuKalam().startLocal(),
                result.inauspicious().rahuKalam().endLocal(), locale);
        String yama = range(result.inauspicious().yamaganda().startLocal(),
                result.inauspicious().yamaganda().endLocal(), locale);
        String kuligai = range(result.inauspicious().gulikaKalam().startLocal(),
                result.inauspicious().gulikaKalam().endLocal(), locale);

        List<String> goodSlots = new ArrayList<>();
        for (GowriSlot slot : result.periods().gowri().day()) {
            if (slot.quality() == ChoghadiyaQuality.AUSPICIOUS) {
                goodSlots.add(range(slot.startLocal(), slot.endLocal(), locale));
            }
        }
        String nalla = goodSlots.isEmpty() ? "—" : String.join(", ", goodSlots);

        String tithi = result.angas().tithis().get(0).name();
        String nakshatra = result.angas().nakshatras().get(0).name();
        String yoga = result.angas().yogas().get(0).name();
        String karana = result.angas().karanas().get(0).name();
        String rasi = result.moon().rashi().name();

        if (locale != null && "ta".equals(locale.getLanguage())) {
            tithi = tamilTithi(tithi);
            nakshatra = tamilNakshatra(nakshatra);
            yoga = tamilYoga(yoga);
            karana = tamilKarana(karana);
            rasi = tamilRasi(rasi);
        }

        List<String> festivals = new ArrayList<>();
        List<String> festivalTypes = new ArrayList<>();
        if (date.getYear() >= 2002 && date.getYear() <= 2040) {
            for (var festival : result.festivals()) {
                if (!festivals.contains(festival.name())) {
                    festivals.add(festival.name());
                    festivalTypes.add(festival.type().value());
                }
            }
        }

        return new DailyData(sunrise, sunset, rahu, yama, kuligai, nalla,
                tithi, nakshatra, yoga, karana, rasi,
                Collections.unmodifiableList(festivals), Collections.unmodifiableList(festivalTypes));
    }

    private static String time(String iso, Locale locale) {
        return OffsetDateTime.parse(iso).format(DateTimeFormatter.ofPattern("h:mm a",
                locale == null ? Locale.getDefault() : locale));
    }

    private static String range(String start, String end, Locale locale) {
        return time(start, locale) + " – " + time(end, locale);
    }

    private static String tamilTithi(String name) {
        String value = name.replace("Shukla ", "வளர்பிறை ").replace("Krishna ", "தேய்பிறை ");
        String[][] names = {{"Pratipada","பிரதமை"},{"Dwitiya","துவிதியை"},{"Tritiya","திரிதியை"},
            {"Chaturthi","சதுர்த்தி"},{"Panchami","பஞ்சமி"},{"Shashthi","சஷ்டி"},{"Saptami","சப்தமி"},
            {"Ashtami","அஷ்டமி"},{"Navami","நவமி"},{"Dashami","தசமி"},{"Ekadashi","ஏகாதசி"},
            {"Dwadashi","துவாதசி"},{"Trayodashi","திரயோதசி"},{"Chaturdashi","சதுர்த்தசி"},
            {"Purnima","பௌர்ணமி"},{"Amavasya","அமாவாசை"}};
        for (String[] pair : names) value = value.replace(pair[0], pair[1]);
        return value;
    }

    private static String tamilNakshatra(String name) {
        String[][] names = {{"Ashwini","அசுவினி"},{"Bharani","பரணி"},{"Krittika","கார்த்திகை"},
            {"Rohini","ரோகிணி"},{"Mrigashira","மிருகசீரிடம்"},{"Ardra","திருவாதிரை"},
            {"Punarvasu","புனர்பூசம்"},{"Pushya","பூசம்"},{"Ashlesha","ஆயில்யம்"},{"Magha","மகம்"},
            {"Purva Phalguni","பூரம்"},{"Uttara Phalguni","உத்திரம்"},{"Hasta","அஸ்தம்"},
            {"Chitra","சித்திரை"},{"Swati","சுவாதி"},{"Vishakha","விசாகம்"},
            {"Anuradha","அனுஷம்"},{"Jyeshtha","கேட்டை"},{"Mula","மூலம்"},
            {"Purva Ashadha","பூராடம்"},{"Uttara Ashadha","உத்திராடம்"},{"Shravana","திருவோணம்"},
            {"Dhanishtha","அவிட்டம்"},{"Shatabhisha","சதயம்"},{"Purva Bhadrapada","பூரட்டாதி"},
            {"Uttara Bhadrapada","உத்திரட்டாதி"},{"Revati","ரேவதி"}};
        for (String[] pair : names) name = name.replace(pair[0], pair[1]);
        return name;
    }

    private static String tamilYoga(String name) {
        String[][] names = {{"Vishkambha","விஷ்கம்பம்"},{"Priti","பிரீதி"},{"Ayushman","ஆயுஷ்மான்"},
            {"Saubhagya","சௌபாக்யம்"},{"Shobhana","சோபனம்"},{"Atiganda","அதிகண்டம்"},
            {"Sukarma","சுகர்மம்"},{"Dhriti","திருதி"},{"Shula","சூலம்"},{"Ganda","கண்டம்"},
            {"Vriddhi","விருத்தி"},{"Dhruva","துருவம்"},{"Vyaghata","வியாகாதம்"},
            {"Harshana","ஹர்ஷணம்"},{"Vajra","வஜ்ரம்"},{"Siddhi","சித்தி"},
            {"Vyatipata","வ்யதீபாதம்"},{"Variyan","வரியான்"},{"Parigha","பரிகம்"},
            {"Shiva","சிவம்"},{"Siddha","சித்தம்"},{"Sadhya","சாத்யம்"},{"Shubha","சுபம்"},
            {"Shukla","சுக்லம்"},{"Brahma","பிரம்மம்"},{"Indra","இந்திரம்"},{"Vaidhriti","வைதிருதி"}};
        for (String[] pair : names) if (pair[0].equals(name)) return pair[1];
        return name;
    }

    private static String tamilKarana(String name) {
        String[][] names = {{"Kimstughna","கிம்ஸ்துக்னம்"},{"Bava","பவம்"},{"Balava","பாலவம்"},
            {"Kaulava","கௌலவம்"},{"Taitila","தைதிலம்"},{"Gara","கரம்"},{"Vanija","வணிஜம்"},
            {"Vishti","விஷ்டி"},{"Shakuni","சகுனி"},{"Chatushpada","சதுஷ்பாதம்"},{"Naga","நாகம்"}};
        for (String[] pair : names) if (pair[0].equals(name)) return pair[1];
        return name;
    }

    private static String tamilRasi(String name) {
        String[][] names = {{"Mesha","மேஷம்"},{"Vrishabha","ரிஷபம்"},{"Mithuna","மிதுனம்"},
            {"Karka","கடகம்"},{"Simha","சிம்மம்"},{"Kanya","கன்னி"},{"Tula","துலாம்"},
            {"Vrischika","விருச்சிகம்"},{"Dhanu","தனுசு"},{"Makara","மகரம்"},
            {"Kumbha","கும்பம்"},{"Meena","மீனம்"}};
        for (String[] pair : names) if (pair[0].equals(name)) return pair[1];
        return name;
    }
}
