package ru.andnekon.ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.andnekon.service.MusicScanService;
import uk.co.caprica.vlcj.factory.MediaPlayerFactory;
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery;
import uk.co.caprica.vlcj.player.base.MediaPlayer;
import uk.co.caprica.vlcj.player.base.MediaPlayerEventListener;
import javafx.scene.media.Media;

public class PlayerView {

    static {
        boolean found = new NativeDiscovery().discover();
        if (!found) {
            System.err.println("VLC native libraries not found.");
        }
    }

    private final MusicScanService msService;

    private final List<String> songs;
    private final Stage stage;

    private final TextField promptField = new TextField();
    private final Button generateBtn = new Button("Update vibe");
    private final ListView<String> playlistView = new ListView<>();

    private MediaPlayerFactory factory = new MediaPlayerFactory();
    private MediaPlayer player;

    public PlayerView(MusicScanService msService, List<String> librarySongs, Stage stage) {
        this.msService = msService;
        this.songs = librarySongs;
        this.stage = stage;
    }

    public void showUi() {
        promptField.setMinHeight(2);;
        VBox root = new VBox(10, promptField, generateBtn, playlistView);
        playlistView.getItems().addAll(songs);
        playlistView.setOnMouseClicked(event -> {
            String selectedTitle = playlistView.getSelectionModel().getSelectedItem();
            if (selectedTitle == null) return;

            playTrack(selectedTitle);
        });
        root.setPrefSize(200, 300);
        stage.setScene(new Scene(root));
        stage.show();
    }

    private void playTrack(String title) {
        try {
            if (player != null) {
                player.controls().stop();
                player.release();
            }

            Path audioPath = msService.getPath(title);
            if (audioPath == null) return;

            // VLCJ accepts raw filesystem paths — no URI conversion needed
            player = factory.mediaPlayers().newMediaPlayer();
            player.media().play(audioPath.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
