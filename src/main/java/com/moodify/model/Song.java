package com.moodify.model;

public class Song {
    private final int id;
    private final String title;
    private final String artist;
    private final String mood;
    private final String filePath;

    public Song(int id, String title, String artist, String mood, String filePath) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.mood = mood;
        this.filePath = filePath;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getMood() { return mood; }
    public String getFilePath() { return filePath; } // CRITICAL for playback

    @Override
    public String toString() {
        // This controls how the song is displayed in the ListView
        return title + " - " + artist;
    }
}