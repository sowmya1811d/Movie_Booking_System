import java.sql.*;

public class DatabaseConnection {
    private static Connection conn = null;

    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                conn = DriverManager.getConnection("jdbc:sqlite:movie_booking.db");
                initializeSchema(); // auto-create tables
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return conn;
    }

    private static void initializeSchema() {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY, username TEXT UNIQUE, password TEXT, role TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS movies (id INTEGER PRIMARY KEY, title TEXT, description TEXT, genre TEXT, image_path TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS slots (id INTEGER PRIMARY KEY, movie_id INTEGER, date TEXT, time TEXT, FOREIGN KEY(movie_id) REFERENCES movies(id))");
            stmt.execute("CREATE TABLE IF NOT EXISTS bookings (id INTEGER PRIMARY KEY, user_id INTEGER, slot_id INTEGER, seats TEXT, total_price REAL, FOREIGN KEY(user_id) REFERENCES users(id))");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
