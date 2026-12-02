package com.company.translator.controller;

import com.company.translator.model.Translator;
import com.company.translator.view.TranslatorView;

import java.util.Scanner;
import java.util.function.Predicate;

public class TranslatorController {

    private final Translator model;
    private final TranslatorView view;
    private final Scanner scanner;

    public TranslatorController(Translator model, TranslatorView view, Scanner scanner) {
        this.model = model;
        this.view = view;
        this.scanner = scanner;
    }

    public void run() {
        view.printLine(String.format(TranslatorView.DICTIONARY_FILLED, model.size()));
        while (true) {
            String choice = readLine(TranslatorView.MENU);
            if (choice == null || choice.equals("0")) {
                view.printLine(TranslatorView.BYE);
                return;
            }
            switch (choice) {
                case "1":
                    translatePhrase();
                    break;
                case "2":
                    addWord();
                    break;
                case "3":
                    view.printDictionary(model.getDictionary());
                    break;
                default:
                    view.printLine(TranslatorView.WRONG_MENU);
            }
        }
    }

    private void translatePhrase() {
        String phrase = readValid(TranslatorView.INPUT_PHRASE, s -> !s.isBlank(), TranslatorView.EMPTY_PHRASE);
        if (phrase != null) {
            view.printTranslation(model.translate(phrase));
        }
    }

    private void addWord() {
        String english = readValid(TranslatorView.INPUT_ENGLISH, Translator::isValidEnglishWord,
                TranslatorView.WRONG_ENGLISH);
        if (english == null) {
            return;
        }
        String ukrainian = readValid(TranslatorView.INPUT_UKRAINIAN, Translator::isValidTranslation,
                TranslatorView.WRONG_UKRAINIAN);
        if (ukrainian == null) {
            return;
        }
        String previous = model.addWord(english, ukrainian);
        if (previous == null) {
            view.printLine(String.format(TranslatorView.WORD_ADDED, english.toLowerCase(), ukrainian.toLowerCase()));
        } else {
            view.printLine(String.format(TranslatorView.WORD_REPLACED, english.toLowerCase(), previous,
                    ukrainian.toLowerCase()));
        }
    }

    private String readValid(String prompt, Predicate<String> validator, String error) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return null;
            }
            if (validator.test(value)) {
                return value;
            }
            view.printLine(error);
        }
    }

    private String readLine(String prompt) {
        view.printMessage(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }
}
