package edu.vitap.lostfound;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

final class Database {
    private Database() {}

    private static Connection connect() throws SQLException {
        Path file = Path.of(System.getProperty("user.home"), ".vitap-lost-found.properties");
        Properties db = new Properties();
        try (var input = Files.newInputStream(file)) {
            db.load(input);
        } catch (IOException e) {
            throw new SQLException("Run tools/Setup.java as the Tomcat user.", e);
        }
        return DriverManager.getConnection(db.getProperty("url"), db.getProperty("user"),
                                           db.getProperty("password"));
    }

    record Item(int id, String title, String kind, String location,
                String image, String description, String date) {}

    static List<Item> sampleItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM sample_items ORDER BY reported_on DESC, id LIMIT 12";
        try (var conn = connect(); var query = conn.prepareStatement(sql);
             var rows = query.executeQuery()) {
            while (rows.next()) {
                items.add(new Item(rows.getInt("id"), rows.getString("title"),
                        rows.getString("kind"), rows.getString("location"), rows.getString("image"),
                        rows.getString("description"), rows.getString("reported_on")));
            }
        }
        return items;
    }

    static boolean authenticate(String email, char[] password) throws SQLException {
        String sql = "SELECT salt, password_hash FROM admins WHERE email = ? AND enabled = TRUE";
        try (var conn = connect(); var query = conn.prepareStatement(sql)) {
            query.setString(1, email);
            try (var row = query.executeQuery()) {
                boolean exists = row.next();
                // Check a dummy value for an unknown account to avoid a faster failure.
                byte[] salt = exists ? row.getBytes("salt") : new byte[16];
                byte[] expected = exists ? row.getBytes("password_hash") : new byte[32];
                return Passwords.matches(password, salt, expected) && exists;
            }
        }
    }
}
