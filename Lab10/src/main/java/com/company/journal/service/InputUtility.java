package com.company.journal.service;

import com.company.journal.view.JournalView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Scanner;
import java.util.function.Predicate;

/**
 * Утилітний клас для введення з консолі.
 * Поле запитується повторно, доки значення не пройде перевірку.
 */
public class InputUtility {

    private static final Logger LOG = LogManager.getLogger(InputUtility.class);

    private final Scanner scanner;
    private final JournalView view;

    public InputUtility(Scanner scanner, JournalView view) {
        this.scanner = scanner;
        this.view = view;
    }

    /**
     * Читає значення поля, доки воно не пройде перевірку.
     *
     * @param promptKey ключ запрошення в ResourceBundle
     * @param validator перевірка
     * @param hintKey   ключ підказки про формат
     */
    public String readValid(String promptKey, Predicate<String> validator, String hintKey) {
        while (true) {
            view.prompt(promptKey);
            String value = nextLine();
            if (validator.test(value)) {
                LOG.debug("Поле «{}» прийнято: «{}»", promptKey, value);
                return value;
            }
            LOG.warn("Неправильне значення поля «{}»: «{}»", promptKey, value);
            view.printFormatted("error.wrongInput", view.text(hintKey));
        }
    }

    /** Читає рядок без перевірки (вибір у меню). */
    public String readLine() {
        return nextLine();
    }

    private String nextLine() {
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Введення завершилося несподівано");
        }
        return scanner.nextLine().trim();
    }
}
