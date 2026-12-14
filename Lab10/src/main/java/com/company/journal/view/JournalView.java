package com.company.journal.view;

import com.company.journal.model.Address;
import com.company.journal.model.JournalEntry;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Представлення. Усі тексти інтерфейсу беруться з ResourceBundle —
 * файлів resources/location/messages_*.properties, по одному на мову.
 */
public class JournalView {

    /** Базове ім'я пакета ресурсів: папка location, файли messages*.properties. */
    public static final String BUNDLE = "location.messages";

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final PrintStream out;
    private ResourceBundle bundle;
    private Language language;

    public JournalView() {
        this(System.out, Language.UKRAINIAN);
    }

    public JournalView(PrintStream out, Language language) {
        this.out = out;
        setLanguage(language);
    }

    /**
     * Перемикає мову інтерфейсу. NoFallbackControl вимикає підстановку мови
     * операційної системи: якщо файлу для мови немає, береться messages.properties.
     */
    public final void setLanguage(Language language) {
        this.language = language;
        this.bundle = ResourceBundle.getBundle(BUNDLE, language.getLocale(),
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }

    public Language getLanguage() {
        return language;
    }

    /** Текст за ключем поточною мовою. */
    public String text(String key) {
        return bundle.getString(key);
    }

    /** Текст із підстановками (%s у файлі ресурсів). */
    public String format(String key, Object... args) {
        return String.format(text(key), args);
    }

    public void prompt(String key) {
        out.print(text(key));
    }

    public void printKey(String key) {
        out.println(text(key));
    }

    public void printFormatted(String key, Object... args) {
        out.println(format(key, args));
    }

    public void printMenu() {
        out.println();
        out.println(text("menu.title"));
        out.println("1. " + text("menu.add"));
        out.println("2. " + text("menu.show"));
        out.println("3. " + text("menu.language"));
        out.println("0. " + text("menu.exit"));
        out.print(text("menu.choice"));
    }

    public void printLanguages() {
        out.println(text("language.title"));
        Language[] all = Language.values();
        for (int i = 0; i < all.length; i++) {
            out.println((i + 1) + ". " + all[i].getNativeName());
        }
        out.print(text("language.choice"));
    }

    public void printEntries(List<JournalEntry> entries) {
        if (entries.isEmpty()) {
            out.println(text("journal.empty"));
            return;
        }
        out.println(text("journal.all"));
        for (int i = 0; i < entries.size(); i++) {
            out.println((i + 1) + ". " + formatEntry(entries.get(i)));
        }
    }

    public String formatEntry(JournalEntry e) {
        return format("entry.format", e.getLastName(), e.getFirstName(),
                e.getBirthDate().format(DATE), e.getPhone(), formatAddress(e.getAddress()));
    }

    private String formatAddress(Address a) {
        return a.getApartment() == null
                ? format("address.format", a.getStreet(), a.getHouse())
                : format("address.formatApartment", a.getStreet(), a.getHouse(), a.getApartment());
    }
}
