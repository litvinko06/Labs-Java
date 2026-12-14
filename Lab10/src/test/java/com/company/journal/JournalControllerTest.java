package com.company.journal;

import com.company.journal.controller.JournalController;
import com.company.journal.model.Journal;
import com.company.journal.service.InputUtility;
import com.company.journal.view.JournalView;
import com.company.journal.view.Language;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JournalControllerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 2);

    private String run(Journal journal, JournalView[] viewHolder, String userInput) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JournalView view = new JournalView(new PrintStream(out, true, StandardCharsets.UTF_8), Language.UKRAINIAN);
        viewHolder[0] = view;
        Scanner scanner = new Scanner(new ByteArrayInputStream(userInput.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        new JournalController(journal, view, new InputUtility(scanner, view), TODAY).run();
        return out.toString(StandardCharsets.UTF_8);
    }

    @Test
    public void testSwitchToEnglishAndAddEntry() {
        Journal journal = new Journal();
        JournalView[] view = new JournalView[1];
        String output = run(journal, view, String.join("\n",
                "3", "7", "2",                                     // неіснуюча мова, потім English
                "1", "Petrenko", "Olha", "15.03.2005", "0501234567", "Khreshchatyk", "12", "45",
                "2", "0"));
        assertEquals(Language.ENGLISH, view[0].getLanguage());
        assertEquals(1, journal.size());
        assertTrue(output.contains("Вибір мови"));                 // меню до перемикання
        assertTrue(output.contains("Такої мови немає."));         // помилка вибору — ще українською
        assertTrue(output.contains("The interface language is now English."));
        assertTrue(output.contains("Petrenko Olha | born: 15.03.2005 | phone: +380501234567 | address: Khreshchatyk St., house 12, flat 45"));
        assertTrue(output.contains("Goodbye."));
    }

    @Test
    public void testWrongInputHintInCurrentLanguage() {
        Journal journal = new Journal();
        JournalView[] view = new JournalView[1];
        String output = run(journal, view, String.join("\n",
                "3", "3",                                           // Deutsch
                "1", "petrenko", "Petrenko", "Olha", "31.02.2005", "15.03.2005", "0501234567",
                "Khreshchatyk", "12", "", "0"));
        assertEquals(1, journal.size());
        assertTrue(output.contains("Ungültige Daten! Mit Großbuchstaben beginnen"));
        assertTrue(output.contains("Ungültige Daten! Format TT.MM.JJJJ"));
    }

    @Test
    public void testUnexpectedEndOfInput() {
        Journal journal = new Journal();
        JournalView[] view = new JournalView[1];
        assertThrows(IllegalStateException.class, () -> run(journal, view, "1\nPetrenko\n"));
        assertEquals(0, journal.size());
    }
}
