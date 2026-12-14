package com.company.db;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Окремий тип для створення з'єднань з базою даних.
 * Параметри (url, user, password) береться з файлу властивостей:
 *  - якщо задано системну властивість db.config — з цього файлу на диску;
 *  - інакше — з db.properties у ресурсах програми (classpath).
 */
public class ConnectionFactory {

    public static final String CONFIG_PROPERTY = "db.config";
    public static final String DEFAULT_RESOURCE = "db.properties";

    private final String url;
    private final String user;
    private final String password;

    public ConnectionFactory(Properties properties) {
        this.url = require(properties, "db.url");
        this.user = properties.getProperty("db.user", "");
        this.password = properties.getProperty("db.password", "");
    }

    /** Створює фабрику з файлу властивостей (див. опис класу). */
    public static ConnectionFactory fromConfig() throws IOException {
        return new ConnectionFactory(loadProperties());
    }

    static Properties loadProperties() throws IOException {
        Properties properties = new Properties();
        String external = System.getProperty(CONFIG_PROPERTY);
        if (external != null) {
            Path path = Paths.get(external);
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            return properties;
        }
        try (InputStream in = ConnectionFactory.class.getClassLoader().getResourceAsStream(DEFAULT_RESOURCE)) {
            if (in == null) {
                throw new IOException("Не знайдено файл " + DEFAULT_RESOURCE + " у ресурсах програми");
            }
            properties.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
        }
        return properties;
    }

    /** Нове з'єднання; закривати його має той, хто викликав (try-with-resources). */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    private static String require(Properties p, String key) {
        String value = p.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("У файлі властивостей немає параметра " + key);
        }
        return value.trim();
    }
}
