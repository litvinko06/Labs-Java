package com.company.db;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ConnectionFactoryTest {

    @AfterEach
    void clear() {
        System.clearProperty(ConnectionFactory.CONFIG_PROPERTY);
    }

    @Test
    void defaultConfigIsReadFromResources() throws Exception {
        ConnectionFactory f = ConnectionFactory.fromConfig();
        assertTrue(f.getUrl().startsWith("jdbc:mysql://localhost:3306/company_db"));
        assertEquals("lab_user", f.getUser());
    }

    @Test
    void externalConfigOverridesResource(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("other.properties");
        Files.writeString(file, "db.url=jdbc:h2:mem:cfg\ndb.user=sa\n");
        System.setProperty(ConnectionFactory.CONFIG_PROPERTY, file.toString());
        ConnectionFactory f = ConnectionFactory.fromConfig();
        assertEquals("jdbc:h2:mem:cfg", f.getUrl());
        try (Connection c = f.getConnection()) {
            assertTrue(c.isValid(1));
        }
    }

    @Test
    void missingUrlIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ConnectionFactory(new Properties()));
    }
}
