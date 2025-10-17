package com.moodify.controller;

import com.moodify.model.Song;
import com.moodify.util.DatabaseUtil;
import com.moodify.service.GeminiService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.event.ActionEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.Node;
import java.io.File;
import java.util.List;

public class MoodifyController {

    private MediaPlayer mediaPlayer;

    @FXML private Label moodLabel;
    @FXML private ListView<Song> songList;
    @FXML private ImageView uploadedImageView;

    // FXML IDs for mood buttons
    @FXML private Button happyButton;
    @FXML private Button sadButton;
    @FXML private Button calmButton;
    @FXML private Button energeticButton;
    @FXML private Button romanticButton;

    // NEW FXML ID for the combined control button
    @FXML private Button playPauseButton;

    public void initialize() {
        // Listener to handle song selection/click and start playback
        songList.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                playSelectedSong(newValue);
            }
        });

        // Start with all manual mood selection buttons DISABLED
        setMoodButtonsDisabled(true);

        handleMoodSelection("Happy");

        moodLabel.setText("Welcome! Please Upload an Image to start Moodify. 🖼️");
    }

    private void setMoodButtonsDisabled(boolean disabled) {
        if (happyButton != null) happyButton.setDisable(disabled);
        if (sadButton != null) sadButton.setDisable(disabled);
        if (calmButton != null) calmButton.setDisable(disabled);
        if (energeticButton != null) energeticButton.setDisable(disabled);
        if (romanticButton != null) romanticButton.setDisable(disabled);
    }

    private void playSelectedSong(Song song) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        try {
            String filePath = song.getFilePath();
            File file = new File(filePath);

            if (!file.exists()) {
                System.err.println("❌ FILE NOT FOUND. Check absolute path in database: " + filePath);
                moodLabel.setText("File not found: " + song.getTitle());
                return;
            }

            String mediaUrl = file.toURI().toString();

            Media media = new Media(mediaUrl);
            mediaPlayer = new MediaPlayer(media);

            // Set the button text to 'Pause' when playback starts
            if (playPauseButton != null) {
                playPauseButton.setText("Pause");
            }

            mediaPlayer.play();

            moodLabel.setText("▶️ Now Playing: " + song.getTitle() + " by " + song.getArtist());

        } catch (Exception e) {
            System.err.println("❌ Error loading or playing media file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void handleMoodSelection(String mood) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
        // Set the button text to 'Play' when stopping/changing songs
        if (playPauseButton != null) {
            playPauseButton.setText("Play");
        }

        // Standardize mood string for database lookup
        String standardizedMood = mood.substring(0, 1).toUpperCase() + mood.substring(1).toLowerCase();

        moodLabel.setText("Songs for: " + standardizedMood);
        List<Song> songs = DatabaseUtil.getSongsByMood(standardizedMood);
        songList.setItems(FXCollections.observableArrayList(songs));
    }

    // --- Mood Handlers (Called by FXML buttons) ---

    @FXML public void handleHappyButton() { handleMoodSelection("Happy"); }
    @FXML public void handleSadButton() { handleMoodSelection("Sad"); }
    @FXML public void handleCalmButton() { handleMoodSelection("Calm"); }
    @FXML public void handleEnergeticButton() { handleMoodSelection("Energetic"); }
    @FXML public void handleRomanticButton() { handleMoodSelection("Romantic"); }

    // --- Playback Controls ---

    /**
     * TOGGLE button for Play/Pause.
     */
    @FXML
    public void handlePlayPauseButton() {
        if (mediaPlayer == null) {
            moodLabel.setText("Please select a song first.");
            return;
        }

        MediaPlayer.Status status = mediaPlayer.getStatus();
        Song selected = songList.getSelectionModel().getSelectedItem();
        String title = (selected != null) ? selected.getTitle() : "song";

        if (status == MediaPlayer.Status.PLAYING) {
            // If playing, pause it and change button to "Play"
            mediaPlayer.pause();
            playPauseButton.setText("Play");
            moodLabel.setText("⏸️ Paused: " + title);
        } else if (status == MediaPlayer.Status.PAUSED || status == MediaPlayer.Status.STOPPED) {
            // If paused or stopped, play it and change button to "Pause"
            mediaPlayer.play();
            playPauseButton.setText("Pause");
            moodLabel.setText("▶️ Now Playing: " + title);
        }
        // If status is READY or UNKNOWN, clicking 'Play' is generally fine.
        else {
            mediaPlayer.play();
            playPauseButton.setText("Pause");
            moodLabel.setText("▶️ Now Playing: " + title);
        }
    }

    @FXML
    public void handleStopButton() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            // Reset button text to "Play" after stopping
            if (playPauseButton != null) {
                playPauseButton.setText("Play");
            }
            moodLabel.setText("⏹️ Stopped.");
        }
    }

    // --- Image Upload & Mood Detection ---

    @FXML
    private void onUploadImage(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image File for Mood Detection");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {

            // 1. VISUAL FEEDBACK: Display the selected image immediately
            try {
                Image image = new Image(selectedFile.toURI().toString());
                uploadedImageView.setImage(image);
            } catch (Exception e) {
                System.err.println("Error loading image for display: " + e.getMessage());
                uploadedImageView.setImage(null);
            }

            // 2. FLOW CONTROL: Ensure manual selection is disabled while API call runs
            setMoodButtonsDisabled(true);
            moodLabel.setText("Image selected. Detecting mood... 🤖");
            System.out.println("✅ Image Selected: " + selectedFile.getAbsolutePath());

            // 3. Perform API Call
            String detectedMood = GeminiService.detectMoodFromImage(selectedFile.getAbsolutePath());

            // 4. Re-enable buttons AFTER analysis is complete
            setMoodButtonsDisabled(false); // Now enabled for manual selection once the detection is done

            // 5. Use the detected mood to update the song list
            if (detectedMood != null && !detectedMood.isEmpty() && !detectedMood.startsWith("Error")) {
                String cleanMood = detectedMood.trim();

                System.out.println("✅ Mood Detected: " + cleanMood);
                moodLabel.setText("Mood Detected: " + cleanMood + ". Loading songs...");

                handleMoodSelection(cleanMood);
            } else {
                // Display the error message from the service
                moodLabel.setText(detectedMood);
                System.err.println("❌ Mood detection failed: " + detectedMood);
            }

        } else {
            System.out.println("Image selection cancelled.");
            moodLabel.setText("Image selection cancelled.");
        }
    }

    // --- Other Utility Handlers ---

    @FXML
    private void onShowSongs(ActionEvent event) {
        handleMoodSelection("Happy");
    }

    @FXML
    private void onDebugPath() {
        Song selectedSong = songList.getSelectionModel().getSelectedItem();
        if (selectedSong != null) {
            File file = new File(selectedSong.getFilePath());
            String status = file.exists() ? "✅ EXISTS" : "❌ NOT FOUND";
            System.out.println("DEBUG Path: " + selectedSong.getFilePath() + " | Status: " + status);
            moodLabel.setText("Path Debug: " + status);
        } else {
            moodLabel.setText("Select a song first for path debug.");
        }
    }
}