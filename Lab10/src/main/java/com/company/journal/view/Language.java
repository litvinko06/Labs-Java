package com.company.journal.view;

import java.util.Locale;

/** Мови інтерфейсу. Назву кожної мови показуємо нею самою, щоб її впізнав носій. */
public enum Language {
    UKRAINIAN(new Locale("uk", "UA"), "Українська"),
    ENGLISH(new Locale("en", "GB"), "English"),
    GERMAN(new Locale("de", "DE"), "Deutsch");

    private final Locale locale;
    private final String nativeName;

    Language(Locale locale, String nativeName) {
        this.locale = locale;
        this.nativeName = nativeName;
    }

    public Locale getLocale() {
        return locale;
    }

    public String getNativeName() {
        return nativeName;
    }
}
