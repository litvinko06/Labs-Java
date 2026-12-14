package com.company.journal.controller;

import com.company.journal.model.Address;
import com.company.journal.model.Journal;
import com.company.journal.model.JournalEntry;
import com.company.journal.service.InputUtility;
import com.company.journal.service.Validator;
import com.company.journal.view.JournalView;
import com.company.journal.view.Language;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;

/** Контролер: обробляє меню, зв'язує введення, модель і представлення. */
public class JournalController {

    private static final Logger LOG = LogManager.getLogger(JournalController.class);

    private final Journal model;
    private final JournalView view;
    private final InputUtility input;
    private final LocalDate today;

    public JournalController(Journal model, JournalView view, InputUtility input, LocalDate today) {
        this.model = model;
        this.view = view;
        this.input = input;
        this.today = today;
    }

    public void run() {
        LOG.info("Головне меню відкрито, мова інтерфейсу: {}", view.getLanguage());
        while (true) {
            view.printMenu();
            String choice = input.readLine();
            LOG.debug("Вибрано пункт меню «{}»", choice);
            switch (choice) {
                case "1":
                    addEntry();
                    break;
                case "2":
                    LOG.info("Перегляд журналу, записів: {}", model.size());
                    view.printEntries(model.getEntries());
                    break;
                case "3":
                    chooseLanguage();
                    break;
                case "0":
                    view.printKey("bye");
                    LOG.info("Користувач завершив роботу, записів у журналі: {}", model.size());
                    return;
                default:
                    LOG.warn("Невідомий пункт меню: «{}»", choice);
                    view.printKey("menu.wrong");
            }
        }
    }

    /** Новий пункт меню «Вибір мови». */
    public void chooseLanguage() {
        Language[] all = Language.values();
        while (true) {
            view.printLanguages();
            String choice = input.readLine();
            if (choice.matches("\\d+")) {
                int index = Integer.parseInt(choice) - 1;
                if (index >= 0 && index < all.length) {
                    Language old = view.getLanguage();
                    view.setLanguage(all[index]);
                    LOG.info("Мову інтерфейсу змінено: {} → {}", old, all[index]);
                    view.printKey("language.changed");
                    return;
                }
            }
            LOG.warn("Неправильний вибір мови: «{}»", choice);
            view.printKey("language.wrong");
        }
    }

    public void addEntry() {
        LOG.debug("Початок введення нового запису");
        String lastName = input.readValid("input.lastName", Validator::isValidName, "hint.name");
        String firstName = input.readValid("input.firstName", Validator::isValidName, "hint.name");
        String birth = input.readValid("input.birthDate", s -> Validator.isValidBirthDate(s, today), "hint.date");
        String phone = input.readValid("input.phone", Validator::isValidPhone, "hint.phone");
        String street = input.readValid("input.street", Validator::isValidStreet, "hint.street");
        String house = input.readValid("input.house", Validator::isValidHouse, "hint.house");
        String apartment = input.readValid("input.apartment", Validator::isValidApartment, "hint.apartment");

        model.addEntry(new JournalEntry(lastName, firstName, Validator.parseDate(birth),
                Validator.normalizePhone(phone),
                new Address(street, house, apartment.isEmpty() ? null : apartment)));
        view.printKey("entry.added");
    }
}
