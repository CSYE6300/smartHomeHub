package edu.neu.csye6300.db;

import io.github.cdimascio.dotenv.Dotenv;
import java.sql.*;

public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
            String url      = dotenv.get("DB_URL");
            String user     = dotenv.get("DB_USER");
            String password = dotenv.get("DB_PASSWORD");
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("[DB] Connected to Supabase PostgreSQL");
            initSchema();
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() { return connection; }

    private void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS devices (
                    id    VARCHAR(50) PRIMARY KEY,
                    name  VARCHAR(100) NOT NULL,
                    type  VARCHAR(50)  NOT NULL,
                    state VARCHAR(50)  NOT NULL
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id   VARCHAR(50) PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    role VARCHAR(20)  NOT NULL
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS command_history (
                    id        SERIAL PRIMARY KEY,
                    user_id   VARCHAR(50),
                    device_id VARCHAR(50),
                    action    VARCHAR(100),
                    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);
            System.out.println("[DB] Schema ready");
        }
    }
}
