package com.vibe.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;

/**
 * Manages DB connection. Uses H2 in dev mode, MySQL in production.
 * Set environment variable VIBE_DB_MODE=mysql to switch.
 */
public class DatabaseManager {
    private static final Logger log = LoggerFactory.getLogger(DatabaseManager.class);
    private static DatabaseManager instance;
    private Connection connection;

    private static final String H2_URL = "jdbc:h2:./vibedb;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1";
    private static final String H2_USER = "sa";
    private static final String H2_PASS = "";

    private DatabaseManager() {
        try {
            String mode = System.getenv("VIBE_DB_MODE");
            if ("mysql".equalsIgnoreCase(mode)) {
                connectMySQL();
            } else {
                connectH2();
            }
            initSchema();
            log.info("Database initialized successfully");
        } catch (Exception e) {
            log.error("Database initialization failed", e);
            throw new RuntimeException(e);
        }
    }

    private void connectH2() throws Exception {
        Class.forName("org.h2.Driver");
        connection = DriverManager.getConnection(H2_URL, H2_USER, H2_PASS);
        log.info("Connected to H2 (dev mode)");
    }

    private void connectMySQL() throws Exception {
        String host     = System.getenv("VIBE_DB_HOST");
        String dbName   = System.getenv("VIBE_DB_NAME");
        String user     = System.getenv("VIBE_DB_USER");
        String pass     = System.getenv("VIBE_DB_PASS");
        String url = "jdbc:mysql://" + host + "/" + dbName + "?useSSL=false&serverTimezone=UTC";
        Class.forName("com.mysql.cj.jdbc.Driver");
        connection = DriverManager.getConnection(url, user, pass);
        log.info("Connected to MySQL");
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                String mode = System.getenv("VIBE_DB_MODE");
                if ("mysql".equalsIgnoreCase(mode)) connectMySQL();
                else connectH2();
            }
        } catch (Exception e) {
            log.error("Reconnection failed", e);
        }
        return connection;
    }

    private void initSchema() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                google_id VARCHAR(100) UNIQUE NOT NULL,
                name VARCHAR(200),
                email VARCHAR(200),
                picture_url TEXT,
                personality_type VARCHAR(50),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS quiz_answers (
                id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                question_id INT NOT NULL,
                answer_value INT NOT NULL,
                answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS reviews (
                id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                place_id VARCHAR(200),
                place_name VARCHAR(300),
                review_type VARCHAR(20) NOT NULL,
                rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
                comment TEXT,
                personality_type VARCHAR(50),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id)
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS app_feedback (
                id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
                comment TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id)
            )
        """);

        stmt.close();
    }
}
