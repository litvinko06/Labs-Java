package com.company.journal;

import com.company.journal.controller.JournalController;
import com.company.journal.model.Journal;
import com.company.journal.service.InputUtility;
import com.company.journal.view.JournalView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.util.Scanner;

/**
 * Завдання 10.2 і 10.3. «Журнал куратора» (з лабораторної 2.2)
 * з логуванням Log4j2 і вибором мови інтерфейсу.
 */
public class JournalMain {

    private static final Logger LOG = LogManager.getLogger(JournalMain.class);

    public static void main(String[] args) {
        LOG.info("Програму запущено");
        JournalView view = new JournalView();
        Journal model = new Journal();
        InputUtility input = new InputUtility(new Scanner(System.in, "UTF-8"), view);
        try {
            new JournalController(model, view, input, LocalDate.now()).run();
        } catch (RuntimeException e) {
            LOG.error("Аварійне завершення програми: {}", e.getMessage(), e);
        }
        LOG.info("Програму завершено");
    }
}
