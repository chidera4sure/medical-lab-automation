import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class for managing the MySQL database connection.
 * Implements a singleton-style connection to avoid creating multiple connections.
 */
public class sqlconnector {

    // ✅ Database connection details
    static final String URL = "jdbc:mysql://localhost:3306/medicallab?autoReconnect=true&useSSL=false";
    static final String USER = "root";
    static final String PASSWORD = "chidera@1";

    // Singleton-style connection (only one active connection at a time)
    private static Connection conn = null;

    /**
     * Returns a Connection object to the database.
     * If no connection exists or the previous one is closed, a new connection is created.
     *
     * @return Connection object to the database
     */
    public static Connection connect() {
        try {
            // Check if a valid connection already exists
            if (conn == null || conn.isClosed()) {
                // Load MySQL JDBC driver (optional for modern JDBC)
                Class.forName("com.mysql.cj.jdbc.Driver");

                // Establish new connection
                conn = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Database connection established successfully!");
            }
        } catch (SQLException e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL JDBC Driver not found: " + e.getMessage());
        }

        return conn;
    }

    /**
     * Closes the database connection if it's currently open.
     * Safe to call multiple times.
     */
    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("🔒 Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("⚠️ Error closing connection: " + e.getMessage());
        }
    }
}
