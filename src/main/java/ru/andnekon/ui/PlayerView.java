package ru.andnekon.ui;

import java.nio.file.Path;
import java.util.List;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.andnekon.service.MusicScanService;
import ru.andnekon.service.PlaylistGenerator;
import uk.co.caprica.vlcj.factory.MediaPlayerFactory;
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery;
import uk.co.caprica.vlcj.player.base.MediaPlayer;
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter;

public class PlayerView {

    static {
        boolean found = new NativeDiscovery().discover();
        if (!found) {
            System.err.println("VLC native libraries not found.");
        }
    }

    private final MusicScanService msService;
    private final PlaylistGenerator playlistGenerator;

    private final List<String> songs;
    private final Stage stage;
    private final ObservableList<String> queue = FXCollections.observableArrayList();

    private final TextField promptField = new TextField();
    private final Button generateBtn = new Button("Update vibe");
    private final ListView<String> queueList = new ListView<>(queue);

    private final Button playButton = new Button("Play");
    private final Button nextButton = new Button("Next");
    private final Button pauseButton = new Button("Pause");

    private MediaPlayerFactory factory = new MediaPlayerFactory();
    private MediaPlayer player;
    private int currentQueueIndex;
    private boolean isPaused = false;

    public PlayerView(
            MusicScanService msService,
            PlaylistGenerator playlistGenerator,
            List<String> librarySongs,
            Stage stage) {
        this.msService = msService;
        this.playlistGenerator = playlistGenerator;
        this.songs = librarySongs;
        this.stage = stage;

        queueList.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(item);
                if (getIndex() == currentQueueIndex) {
                    setStyle("-fx-font-weight: bold;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    public void showUi() {
        HBox controlsBox = new HBox(10, playButton, nextButton, pauseButton);

        VBox root = new VBox(10, queueList, controlsBox, promptField, generateBtn );

        generateBtn.setOnMouseClicked(event -> {
            List<String> playlist = playlistGenerator.generate("", songs);

            String current = null;
            if (!queue.isEmpty()) {
                current = queue.get(currentQueueIndex);
            }
            queue.clear();
            if (current != null) {
                queue.add(current);
            }
            queue.addAll(playlist);
            currentQueueIndex = 0;
        });

        setControls();

        stage.setScene(new Scene(root));
        stage.show();
    }

    private void setControls() {
        playButton.setOnMouseClicked(event -> {
            playTrack(queue.get(currentQueueIndex));
        });

        nextButton.setOnMouseClicked(event -> {
            if (queue.isEmpty()) {
                return;
            }
            currentQueueIndex++;
            if (currentQueueIndex >= queue.size()) {
                currentQueueIndex = 0;
            }
            playTrack(queue.get(currentQueueIndex));
        });
        pauseButton.setOnMouseClicked(e -> {
            if (player == null) {
                return;
            }
            player.controls().pause();
            isPaused = !isPaused;
            pauseButton.setText(isPaused ? "Resume" : "Pause");
        });
    }

    private void playTrack(String title) {
        try {
            if (player != null) {
                player.controls().stop();
                player.release();
            }

            Path audioPath = msService.getPath(title);
            if (audioPath == null) return;

            player = factory.mediaPlayers().newMediaPlayer();

            player.events().addMediaPlayerEventListener(new MediaPlayerEventAdapter() {
                @Override
                public void finished(MediaPlayer mediaPlayer) {
                    Platform.runLater(() -> {
                        currentQueueIndex++;
                        if (currentQueueIndex < queue.size()) {
                            playTrack(queue.get(currentQueueIndex));
                        }
                    });
                }

                @Override
                public void error(MediaPlayer mediaPlayer) {
                    Platform.runLater(() -> {
                        currentQueueIndex++;
                        if (currentQueueIndex < queue.size()) {
                            playTrack(queue.get(currentQueueIndex));
                        }
                    });
                }
            });

            player.media().play(audioPath.toString());

            Platform.runLater(() -> queueList.refresh());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
