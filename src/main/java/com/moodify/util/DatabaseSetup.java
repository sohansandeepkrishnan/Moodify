package com.moodify.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseSetup {
    public static void main(String[] args) {
        // NOTE: Make sure the database 'moodifydb' exists in MySQL
        String url = "jdbc:mysql://localhost:3306/moodifydb";
        String user = "root";
        String password = "Password"; // <-- USE YOUR ACTUAL MYSQL PASSWORD

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {

            // Step 1: Create the table if it doesn't exist
            stmt.execute("CREATE TABLE IF NOT EXISTS songs (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT," +
                    "title VARCHAR(100) NOT NULL," +
                    "artist VARCHAR(100) NOT NULL," +
                    "mood VARCHAR(50) NOT NULL," +
                    "filePath VARCHAR(255) NOT NULL)");

            // Step 2: Delete all old data and reset AUTO_INCREMENT counter
            stmt.executeUpdate("TRUNCATE TABLE songs");

            // Step 3: Insert YOUR personalized songs (FilePaths are PLACEHOLDERS)
            stmt.executeUpdate("INSERT INTO songs (title, artist, mood, filePath) VALUES" +
                    // HAPPY SONGS
                    "('Daisies', 'Justin Bieber', 'Happy', 'songs/jb_daisies.mp3')," +
                    "('Raindrops Keep Fallin'' on My Head', 'B.J. Thomas', 'Happy', 'songs/bjthomas_raindrops.mp3')," +
                    "('All That', 'BROCKHAMPTON', 'Happy', 'songs/brockhampton_all_that.mp3')," +
                    "('Be Sweet', 'Japanese Breakfast', 'Happy', 'songs/japanese_breakfast_besweet.mp3')," +
                    "('Rock with You', 'Michael Jackson', 'Happy', 'songs/mj_rock_with_you.mp3')," +

                    // SAD SONGS
                    "('About You', 'The 1975', 'Sad', 'songs/1975_about_you.mp3')," +
                    "('Over and Over', 'Love Spells', 'Sad', 'songs/lovespells_over_and_over.mp3')," +
                    "('Nobody New', 'The Marias', 'Sad', 'songs/marias_nobody_new.mp3')," +
                    "('Slow Dancing in The Dark', 'Joji', 'Sad', 'songs/joji_slow_dancing.mp3')," +
                    "('Wots... Uh the Deal', 'Pink Floyd', 'Sad', 'songs/pinkfloyd_wots_uh_the_deal.mp3')," +

                    // CALM SONGS
                    "('Home', 'Mac Demarco', 'Calm', 'songs/macdemarco_home.mp3')," +
                    "('After the Storm', 'Kali Uchis', 'Calm', 'songs/kaliuchis_after_the_storm.mp3')," +
                    "('Two Doors Down', 'Harriet Dagnall', 'Calm', 'songs/harrietdagnall_two_doors_down.mp3')," +
                    "('Nebulkal', 'Sushin Shyam', 'Calm', 'songs/sushinshyam_nebulkal.mp3')," +
                    "('Good News', 'Mac Miller', 'Calm', 'songs/macmiller_good_news.mp3')," +

                    // ENERGETIC SONGS
                    "('Dumbo', 'Travis Scott', 'Energetic', 'songs/travisscott_dumbo.mp3')," +
                    "('Bodies', 'Offset', 'Energetic', 'songs/offset_bodies.mp3')," +
                    "('Off the Grid', 'Kanye West', 'Energetic', 'songs/kanyewest_off_the_grid.mp3')," +
                    "('Headlines', 'Drake', 'Energetic', 'songs/drake_headlines.mp3')," +
                    "('Die Hard', 'Kendrick Lamar', 'Energetic', 'songs/kendricklamar_die_hard.mp3')," +

                    // ROMANTIC SONGS
                    "('Are You Bored Yet?', 'The Wallows', 'Romantic', 'songs/wallows_areyouboredyet.mp3')," +
                    "('I Like Her', 'Mac Demarco', 'Romantic', 'songs/macdemarco_ilikeher.mp3')," +
                    "('cold/mess', 'Prateek Kuhad', 'Romantic', 'songs/prateekkuhad_coldmess.mp3')," +
                    "('Everyone Adores You', 'Matt Maltese', 'Romantic', 'songs/mattmaltese_everyoneadoresyou.mp3')");

            System.out.println("✅ MySQL Database setup complete! Personalized songs added successfully.");

        } catch (Exception e) {
            System.err.println("MySQL Database setup error. Check configuration and run Maven Reimport/Clean Install: " + e.getMessage());
        }
    }
}