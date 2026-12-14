package com.company.journal;

import com.company.journal.view.JournalView;
import com.company.journal.view.Language;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LocalizationTest {

    private static ResourceBundle bundle(Locale locale) {
        return ResourceBundle.getBundle(JournalView.BUNDLE, locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }

    /** У кожному мовному файлі мають бути ті самі ключі, що й у файлі за замовчуванням. */
    @Test
    public void testAllLanguagesHaveAllKeys() {
        Set<String> defaultKeys = ResourceBundle.getBundle(JournalView.BUNDLE, Locale.ROOT).keySet();
        for (Language language : Language.values()) {
            ResourceBundle b = bundle(language.getLocale());
            assertEquals(language.getLocale(), b.getLocale(), "файл для " + language + " не знайдено");
            for (String key : defaultKeys) {
                assertTrue(b.containsKey(key), language + ": немає ключа " + key);
                assertFalse(b.getString(key).isBlank(), language + ": порожнє значення " + key);
            }
        }
    }

    @Test
    public void testTextsDifferBetweenLanguages() {
        String uk = bundle(Language.UKRAINIAN.getLocale()).getString("menu.language");
        String en = bundle(Language.ENGLISH.getLocale()).getString("menu.language");
        String de = bundle(Language.GERMAN.getLocale()).getString("menu.language");
        assertEquals("Вибір мови", uk);
        assertEquals("Choose language", en);
        assertEquals("Sprache wählen", de);
    }

    @Test
    public void testUtf8AndTrailingSpacesKept() {
        assertEquals("Ім'я студента: ", bundle(Language.UKRAINIAN.getLocale()).getString("input.firstName"));
        assertEquals("Straße: ", bundle(Language.GERMAN.getLocale()).getString("input.street"));
    }

    @Test
    public void testUnknownLocaleFallsBackToDefaultUkrainian() {
        ResourceBundle b = bundle(new Locale("fr", "FR"));
        assertEquals("Вибір мови", b.getString("menu.language"));
    }

    @Test
    public void testViewSwitchesLanguage() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JournalView view = new JournalView(new PrintStream(out, true, StandardCharsets.UTF_8), Language.UKRAINIAN);
        String ukMenu = view.text("menu.add");
        view.setLanguage(Language.ENGLISH);
        assertEquals("Add an entry", view.text("menu.add"));
        assertNotEquals(ukMenu, view.text("menu.add"));
        assertEquals("Invalid data! X", view.format("error.wrongInput", "X"));
    }
}
