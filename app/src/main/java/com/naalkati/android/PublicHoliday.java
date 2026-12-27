package com.naalkati.android;

import java.util.Collections;
import java.util.List;

public final class PublicHoliday {
    public final String date;
    public final String name;
    public final String countryCode;
    public final boolean national;
    public final List<String> subdivisionCodes;

    public PublicHoliday(String date, String name, String countryCode, boolean national) {
        this(date, name, countryCode, national, Collections.emptyList());
    }

    public PublicHoliday(String date, String name, String countryCode, boolean national,
                         List<String> subdivisionCodes) {
        this.date = date;
        this.name = name;
        this.countryCode = countryCode;
        this.national = national;
        this.subdivisionCodes = Collections.unmodifiableList(subdivisionCodes);
    }
}
