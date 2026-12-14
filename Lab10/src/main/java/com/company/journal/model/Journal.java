package com.company.journal.model;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Модель: журнал куратора — список записів. */
public class Journal {

    private static final Logger LOG = LogManager.getLogger(Journal.class);

    private final List<JournalEntry> entries = new ArrayList<>();

    public void addEntry(JournalEntry entry) {
        if (entry == null) {
            LOG.error("Спроба додати до журналу порожній запис (null)");
            throw new IllegalArgumentException("Запис не може бути null");
        }
        entries.add(entry);
        LOG.info("До журналу додано запис №{}: {}", entries.size(), entry);
    }

    public int size() {
        return entries.size();
    }

    public List<JournalEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
