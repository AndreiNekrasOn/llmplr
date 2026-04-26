package ru.andnekon.service;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import ru.andnekon.exception.InvalidPropertiesException;
import ru.andnekon.util.ConfigLocator;

public class ConfigService {

    public static final String LIB_DIR_PROP_NAME = "library_dir";
    public static final String API_PROVIDER_PROP_NAME = "api_provider";

    public ConfigService() {
    }

    public Properties readConfig(String filePath)
            throws FileNotFoundException, IOException, InvalidPropertiesException {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream(filePath)) {
            prop.load(fis);
        }
        verifyProperties(prop);
        return prop;
    }

    private void verifyProperties(Properties prop) {
        if (!prop.containsKey(LIB_DIR_PROP_NAME) || !prop.containsKey(API_PROVIDER_PROP_NAME)) {
            throw new InvalidPropertiesException("Missing property");
        }
    }

    public Path createDefaultConfig() throws IOException {
        Path configDir = ConfigLocator.getDefaultConfigDir();
        Files.createDirectories(configDir);
        Path defaultConfig = configDir.resolve("config.properties");
        Properties defaults = new Properties();
        defaults.setProperty("library_dir",
                Path.of(System.getProperty("user.home"), "Music").toString());
        defaults.setProperty("api_provider", "ollama");
        try (OutputStream out = Files.newOutputStream(defaultConfig)) {
            defaults.store(out, "Default LLM Music Player configuration");
        }
        System.out.println("Created default config at: " + defaultConfig);
        return defaultConfig;
    }
}
