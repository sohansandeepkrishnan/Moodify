package com.moodify.util;

import com.moodify.model.Song;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseUtil {
    // Database Configuration - Centralized for easy changes
    private static final String URL = "jdbc:mysql://localhost:3306/moodifydb";
    private static final String USER = "root";
    private static final String PASSWORD = "Password"; // <-- USE YOUR ACTUAL MYSQL PASSWORD

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static List<Song> getSongsByMood(String mood) {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT id, title, artist, mood, filePath FROM songs WHERE mood = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, mood);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String title = rs.getString("title");
                    String artist = rs.getString("artist");
                    String fetchedMood = rs.getString("mood");
                    String filePath = rs.getString("filePath");

                    songs.add(new Song(id, title, artist, fetchedMood, filePath));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching songs for mood: " + mood + ". Details: " + e.getMessage());
        }
        return songs;
    }
}