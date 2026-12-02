package com.company.translator;

import com.company.translator.controller.TranslatorController;
import com.company.translator.model.DictionaryData;
import com.company.translator.model.Translator;
import com.company.translator.view.TranslatorView;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Перевірка роботи меню з підставленим введенням з клавіатури. */
public class TranslatorControllerTest {

    private String run(Translator translator, String input) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        TranslatorView view = new TranslatorView(new PrintStream(out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        new TranslatorController(translator, view, scanner).run();
        return out.toString(StandardCharsets.UTF_8);
    }

    @Test
    public void testAddWordFromKeyboardWithWrongInput() {
        Translator translator = new Translator();
        String output = run(translator, String.join("\n",
                "2", "кава", "coffee", "coffee", "кава",   // неправильне англійське, потім неправильний переклад
                "1", "", "My coffee",                     // порожня фраза → повторне введення
                "0"));
        assertEquals("кава", translator.getTranslation("coffee"));
        assertTrue(output.contains(TranslatorView.WRONG_ENGLISH));
        assertTrue(output.contains(TranslatorView.WRONG_UKRAINIAN));
        assertTrue(output.contains(TranslatorView.EMPTY_PHRASE));
        assertTrue(output.contains(TranslatorView.TRANSLATION + "My кава"));
        assertTrue(output.contains(TranslatorView.UNKNOWN_WORDS + "my"));
    }

    @Test
    public void testTranslateShowDictionaryAndWrongMenu() {
        Translator translator = new Translator();
        DictionaryData.fill(translator);
        String output = run(translator, String.join("\n", "1", "Good morning, teacher!", "3", "9", "0"));
        assertTrue(output.contains(TranslatorView.TRANSLATION + "Добрий ранок, викладач!"));
        assertTrue(output.contains(String.format(TranslatorView.DICTIONARY, translator.size())));
        assertTrue(output.contains(TranslatorView.WRONG_MENU));
        assertTrue(output.contains(TranslatorView.BYE));
    }

    @Test
    public void testReplaceMessage() {
        Translator translator = new Translator();
        translator.addWord("cat", "кіт");
        String output = run(translator, String.join("\n", "2", "cat", "котик", "0"));
        assertTrue(output.contains(String.format(TranslatorView.WORD_REPLACED, "cat", "кіт", "котик")));
    }
}
