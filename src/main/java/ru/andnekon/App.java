package ru.andnekon;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import ru.andnekon.service.ConfigService;
import ru.andnekon.service.LlmPlaylistGenerator;
import ru.andnekon.service.MusicScanService;
import ru.andnekon.service.PlaylistGenerator;
import ru.andnekon.service.RandomPlaylistGenerator;
import ru.andnekon.service.TitleMatcherService;
import ru.andnekon.ui.PlayerView;
import ru.andnekon.util.ConfigLocator;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        try {
            ConfigService configService = new ConfigService();
            Path configPath = ConfigLocator.findConfigPath().orElseGet(() -> {
                try {
                    return configService.createDefaultConfig();
                } catch (IOException e) {
                    throw new RuntimeException("Failed to create default config", e);
                }
            });
            Properties config = configService.readConfig(configPath.toString());
            MusicScanService msService = new MusicScanService(
                    config.getProperty(ConfigService.LIB_DIR_PROP_NAME));
            List<String> libraryContent = msService.scan();
            PlaylistGenerator playlistGenerator = new LlmPlaylistGenerator(config);
            PlayerView playerView = new PlayerView(msService, playlistGenerator, libraryContent, stage);
            playerView.showUi();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(e);
        }
    }

    public static void main(String[] args) {
        launch();
    }

    // llm-generated
    private void showAlert(Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Configuration Error");
        alert.setHeaderText("Failed to load configuration");
        alert.setContentText(e.getMessage() != null ? e.getMessage() : "Invalid configuration file");
        TextArea traceArea = new TextArea(getStackTraceAsString(e));
        traceArea.setEditable(false);
        traceArea.setWrapText(true);
        traceArea.setMaxWidth(Double.MAX_VALUE);
        traceArea.setMaxHeight(100);
        alert.getDialogPane().setExpandableContent(traceArea);
        alert.showAndWait();
        Platform.exit();
    }

    private String getStackTraceAsString(Throwable t) {
        java.io.PrintWriter sw = new java.io.PrintWriter(new java.io.StringWriter());
        t.printStackTrace(sw);
        return sw.toString();
    }
}