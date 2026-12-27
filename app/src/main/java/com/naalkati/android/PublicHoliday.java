package com.naalkati.android;

public final class PublicHoliday {
    public final String date;
    public final String name;
    public final String countryCode;
    public final boolean national;

    public PublicHoliday(String date, String name, String countryCode, boolean national) {
        this.date = date;
        this.name = name;
        this.countryCode = countryCode;
        this.national = national;
    }
}
