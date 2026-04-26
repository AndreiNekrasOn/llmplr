package ru.andnekon.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
  * author: Qwen3.6-Plus
  */
public class ConfigLocator {
    private static final String APP_NAME = "llmplr";
    private static final String CONFIG_FILE = "config.properties";

    public static Optional<Path> findConfigPath() {
        String os = System.getProperty("os.name").toLowerCase();
        Path configPath;

        if (os.contains("win")) {
            // Windows: %APPDATA%\llmplr\config.properties
            String appData = System.getenv("APPDATA");
            configPath = appData != null
                ? Path.of(appData, APP_NAME, CONFIG_FILE)
                : Path.of(System.getProperty("user.home"), APP_NAME, CONFIG_FILE);
        } else if (os.contains("mac")) {
            // macOS: ~/Library/Application Support/llmplr/config.properties
            configPath = Path.of(System.getProperty("user.home"),
                               "Library", "Application Support", APP_NAME, CONFIG_FILE);
        } else {
            // Linux/Unix: Respect XDG_CONFIG_HOME, fallback to ~/.config
            String xdgConfig = System.getenv("XDG_CONFIG_HOME");
            Path base = (xdgConfig != null && !xdgConfig.isEmpty())
                ? Path.of(xdgConfig)
                : Path.of(System.getProperty("user.home"), ".config");
            configPath = base.resolve(APP_NAME).resolve(CONFIG_FILE);
        }
        return Files.exists(configPath) ? Optional.of(configPath) : Optional.empty();
    }

    // Helper to get the directory for *writing* a default config if missing
    public static Path getDefaultConfigDir() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return Path.of(System.getenv("APPDATA"), APP_NAME);
        } else if (os.contains("mac")) {
            return Path.of(System.getProperty("user.home"), "Library", "Application Support", APP_NAME);
        } else {
            String xdgConfig = System.getenv("XDG_CONFIG_HOME");
            return (xdgConfig != null && !xdgConfig.isEmpty())
                ? Path.of(xdgConfig, APP_NAME)
                : Path.of(System.getProperty("user.home"), ".config", APP_NAME);
        }
    }
}
