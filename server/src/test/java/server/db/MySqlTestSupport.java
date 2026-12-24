package server.db;

import org.junit.Assume;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

/**
 * JDBC access to the test schema, for checking results independently of Hibernate.
 */
public class MySqlTestSupport {

    private MySqlTestSupport() {
    }

    // skips the calling test if MySQL can't be reached
    public static Connection connect() throws IOException {
        Properties props = new Properties();
        try (InputStream in = MySqlTestSupport.class.getResourceAsStream("/hibernate.properties")) {
            props.load(in);
        }
        String url = props.getProperty("hibernate.connection.url");
        // the tables are dropped on startup, never run on the real schema
        if (!url.contains("/eventplanner_test?")) {
            throw new IllegalStateException("Tests must use the test schema");
        }
        String envUser = System.getenv("EVENTPLANNER_DB_USER");
        String user = envUser != null ? envUser : props.getProperty("hibernate.connection.username");
        try {
            return DriverManager.getConnection(url, user, System.getenv("EVENTPLANNER_DB_PASSWORD"));
        } catch (SQLException e) {
            System.err.println("Test skipped, no MySQL connection: " + e.getMessage());
            Assume.assumeNoException(e);
            return null; // unreachable
        }
    }

    public static int count(Connection jdbc, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = jdbc.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }
}
