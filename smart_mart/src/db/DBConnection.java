package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Connection utility class using JDBC with MySQL.
 * Manages singleton connection establishing and lifecycle.
 */
public class DBConnection {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DB_NAME = "smartmart_db";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = "root123";

    private static String url;
    private static String username;
    private static String password;

    static {
        // Load configurations from System environment or default fallbacks
        String host = System.getenv("DB_HOST") != null ? System.getenv("DB_HOST") : DEFAULT_HOST;
        String port = System.getenv("DB_PORT") != null ? System.getenv("DB_PORT") : DEFAULT_PORT;
        String dbName = System.getenv("DB_NAME") != null ? System.getenv("DB_NAME") : DEFAULT_DB_NAME;
        
        username = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : DEFAULT_USER;
        password = System.getenv("DB_PASS") != null ? System.getenv("DB_PASS") : DEFAULT_PASS;
        
        url = String.format("jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                host, port, dbName);

        try {
            // Register MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Warning: MySQL JDBC Driver not found on classpath!");
            System.err.println("Ensure mysql-connector-j jar is added to your project build path / lib directory.");
        }
    }

    /**
     * Obtains a active Connection object to MySQL database.
     * @return Connection object
     * @throws SQLException if database access fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Utility method to test database connectivity.
     * @return true if connection is successful, false otherwise.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Allows custom override of database credentials dynamically at runtime.
     */
    public static void setCredentials(String customUrl, String customUser, String customPass) {
        url = customUrl;
        username = customUser;
        password = customPass;
    }
}
