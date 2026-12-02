package com.company.translator.view;

import com.company.translator.model.TranslationResult;

import java.io.PrintStream;
import java.util.Map;


public class TranslatorView {

    public static final String MENU = "\n===== ПЕРЕКЛАДАЧ EN → UA =====\n"
            + "1. Перекласти фразу\n"
            + "2. Додати пару слів до словника\n"
            + "3. Показати словник\n"
            + "0. Вихід\n"
            + "Ваш вибір: ";
    public static final String WRONG_MENU = "Невідомий пункт меню. Введіть число від 0 до 3.";
    public static final String DICTIONARY_FILLED = "Словник наповнено, кількість пар слів: %d.";
    public static final String INPUT_PHRASE = "Введіть фразу англійською: ";
    public static final String EMPTY_PHRASE = "Фраза порожня. Введіть хоча б одне слово.";
    public static final String TRANSLATION = "Переклад: ";
    public static final String UNKNOWN_WORDS = "Немає у словнику (залишено без перекладу): ";
    public static final String INPUT_ENGLISH = "Англійське слово: ";
    public static final String INPUT_UKRAINIAN = "Український переклад: ";
    public static final String WRONG_ENGLISH = "Неправильні дані! Лише латинські літери, можливо з апострофом або дефісом (don't, well-known).";
    public static final String WRONG_UKRAINIAN = "Неправильні дані! Лише українські літери, апостроф, дефіс; можна кілька слів через пробіл.";
    public static final String WORD_ADDED = "Пару «%s — %s» додано до словника.";
    public static final String WORD_REPLACED = "Переклад слова «%s» змінено: «%s» → «%s».";
    public static final String DICTIONARY = "Словник, кількість пар: %d";
    public static final String BYE = "Роботу програми завершено.";

    private final PrintStream out;

    public TranslatorView() {
        this(System.out);
    }

    public TranslatorView(PrintStream out) {
        this.out = out;
    }

    public void printMessage(String message) {
        out.print(message);
    }

    public void printLine(String message) {
        out.println(message);
    }

    public void printTranslation(TranslationResult result) {
        out.println(TRANSLATION + result.getText());
        if (!result.isComplete()) {
            out.println(UNKNOWN_WORDS + String.join(", ", result.getUnknownWords()));
        }
    }

    public void printDictionary(Map<String, String> dictionary) {
        out.println(String.format(DICTIONARY, dictionary.size()));
        int i = 0;
        StringBuilder row = new StringBuilder();
        for (Map.Entry<String, String> e : dictionary.entrySet()) {
            row.append(String.format("%-30s", e.getKey() + " — " + e.getValue()));
            if (++i % 3 == 0) {                       // по три пари в рядку, щоб список був компактним
                out.println(row.toString().stripTrailing());
                row.setLength(0);
            }
        }
        if (row.length() > 0) {
            out.println(row.toString().stripTrailing());
        }
    }
}
