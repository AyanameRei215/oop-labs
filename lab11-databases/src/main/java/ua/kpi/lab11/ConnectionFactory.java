package ua.kpi.lab11;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Створює з'єднання з БД за параметрами з файлу властивостей. */
public class ConnectionFactory {
    private final Properties properties = new Properties();

    public ConnectionFactory(String resourceName) {
        try (InputStream in = ConnectionFactory.class.getResourceAsStream("/" + resourceName)) {
            if (in == null) {
                throw new IllegalStateException("Не знайдено файл " + resourceName);
            }
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Не вдалося прочитати " + resourceName, e);
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password"));
    }
}
