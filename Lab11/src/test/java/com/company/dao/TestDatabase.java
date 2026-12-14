package com.company.dao;

import com.company.db.ConnectionFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Тестова база: вбудована H2 у режимі MySQL, у пам'яті, нова для кожного тесту.
 * Створюється тими самими скриптами sql/02_schema.sql і sql/03_data.sql, що й справжня база.
 */
public final class TestDatabase {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestDatabase() {
    }

    public static ConnectionFactory create() throws IOException, SQLException {
        Properties p = new Properties();
        p.setProperty("db.url", "jdbc:h2:mem:company" + COUNTER.incrementAndGet()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        p.setProperty("db.user", "sa");
        p.setProperty("db.password", "");
        ConnectionFactory factory = new ConnectionFactory(p);
        try (Connection c = factory.getConnection(); Statement st = c.createStatement()) {
            for (String file : new String[]{"sql/02_schema.sql", "sql/03_data.sql"}) {
                for (String sql : statements(Path.of(file))) {
                    st.execute(sql);
                }
            }
        }
        return factory;
    }

    private static String[] statements(Path file) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("--") || trimmed.startsWith("SET NAMES")) {
                continue;                          // коментарі та команда кодування MySQL
            }
            int comment = line.indexOf("--");
            sb.append(comment >= 0 ? line.substring(0, comment) : line).append('\n');
        }
        return java.util.Arrays.stream(sb.toString().split(";"))
                .map(String::trim).filter(s -> !s.isEmpty()).toArray(String[]::new);
    }
}
