package com.company.journal;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.ConsoleAppender;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.core.filter.ThresholdFilter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Перевіряє налаштування log4j2.xml: не всі повідомлення доходять до пункту призначення.
 * Для тесту файл журналу пишеться в target/, щоб не засмічувати logs/.
 */
public class LoggingConfigTest {

    private static final Path LOG_FILE = Paths.get("target", "test-logs", "journal-test.log");
    private static LoggerContext context;

    @BeforeAll
    public static void setUp() throws IOException {
        Files.deleteIfExists(LOG_FILE);
        System.setProperty("logFile", LOG_FILE.toString());
        context = Configurator.initialize("test", "log4j2.xml");
    }

    @AfterAll
    public static void tearDown() {
        Configurator.shutdown(context);
        System.clearProperty("logFile");
    }

    @Test
    public void testLoggerLevels() {
        Configuration config = context.getConfiguration();
        assertEquals(Level.INFO, config.getRootLogger().getLevel());
        assertEquals(Level.DEBUG, config.getLoggerConfig("com.company.journal.service.InputUtility").getLevel());
        assertEquals(Level.INFO, config.getLoggerConfig("com.company.journal.controller.JournalController").getLevel());
    }

    @Test
    public void testConsoleOnlyWarnAndAbove() {
        ConsoleAppender console = context.getConfiguration().getAppender("Console");
        Filter filter = console.getFilter();
        assertTrue(filter instanceof ThresholdFilter);
        assertEquals(Filter.Result.DENY, ((ThresholdFilter) filter).filter(null, Level.INFO, null, (Object) null, null));
        assertEquals(Filter.Result.ACCEPT, ((ThresholdFilter) filter).filter(null, Level.WARN, null, (Object) null, null));
        assertEquals(Filter.Result.ACCEPT, ((ThresholdFilter) filter).filter(null, Level.ERROR, null, (Object) null, null));
    }

    @Test
    public void testWhatReachesTheFile() throws IOException {
        Logger controller = context.getLogger("com.company.journal.controller.JournalController");
        Logger service = context.getLogger("com.company.journal.service.InputUtility");

        controller.debug("controller-debug");   // відкидається реєстратором (INFO)
        controller.info("controller-info");     // у файл
        service.debug("service-debug");         // у файл (реєстратор пакета service — DEBUG)
        service.warn("service-warn");           // у файл і в консоль

        String log = new String(Files.readAllBytes(LOG_FILE), StandardCharsets.UTF_8);
        assertFalse(log.contains("controller-debug"));
        assertTrue(log.contains("controller-info"));
        assertTrue(log.contains("service-debug"));
        assertTrue(log.contains("service-warn"));
    }
}
