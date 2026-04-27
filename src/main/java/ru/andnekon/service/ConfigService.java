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

    // Required
    public static final String LIB_DIR_PROP_NAME = "library_dir";
    public static final String LLM_PROVIDER_PROP_NAME = "llm_provider";

    // Optional
    public static final String LLM_API_URL_PROP_NAME = "llm_api_url";
    public static final String LLM_API_KEY_PROP_NAME = "llm_api_key";
    public static final String LLM_MODEL_PROP_NAME = "llm_model";

    // Default
    public static final String DEFAULT_PROVIDER = "ollama";
    public static final String DEFAULT_API_URL = "http://localhost:11434/v1";
    public static final String DEFAULT_MODEL = "llama3.2:latest";

    public ConfigService() {
    }

    public Properties readConfig(String filePath)
            throws FileNotFoundException, IOException, InvalidPropertiesException {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream(filePath)) {
            prop.load(fis);
        }
        verifyProperties(prop);
        normalizeProperties(prop);
        return prop;
    }

    private void verifyProperties(Properties prop) throws InvalidPropertiesException {
        if (!prop.containsKey(LIB_DIR_PROP_NAME)) {
            throw new InvalidPropertiesException("Missing required property: " + LIB_DIR_PROP_NAME);
        }
        if (!prop.containsKey(LLM_PROVIDER_PROP_NAME)) {
            throw new InvalidPropertiesException("Missing required property: " + LLM_PROVIDER_PROP_NAME);
        }
    }

    private void normalizeProperties(Properties prop) {
        if (!prop.containsKey(LLM_API_URL_PROP_NAME) || prop.getProperty(LLM_API_URL_PROP_NAME).isBlank()) {
            prop.setProperty(LLM_API_URL_PROP_NAME, DEFAULT_API_URL);
        }
        if (!prop.containsKey(LLM_MODEL_PROP_NAME) || prop.getProperty(LLM_MODEL_PROP_NAME).isBlank()) {
            prop.setProperty(LLM_MODEL_PROP_NAME, DEFAULT_MODEL);
        }
        if (!prop.containsKey(LLM_API_KEY_PROP_NAME)) {
            prop.setProperty(LLM_API_KEY_PROP_NAME, "");
        }
    }

    public Path createDefaultConfig() throws IOException {
        Path configDir = ConfigLocator.getDefaultConfigDir();
        Files.createDirectories(configDir);
        Path defaultConfig = configDir.resolve("config.properties");

        Properties defaults = new Properties();
        defaults.setProperty(LIB_DIR_PROP_NAME,
                Path.of(System.getProperty("user.home"), "Music").toString());
        defaults.setProperty(LLM_PROVIDER_PROP_NAME, DEFAULT_PROVIDER);
        defaults.setProperty(LLM_API_URL_PROP_NAME, DEFAULT_API_URL);
        defaults.setProperty(LLM_API_KEY_PROP_NAME, "");
        defaults.setProperty(LLM_MODEL_PROP_NAME, DEFAULT_MODEL);
        try (OutputStream out = Files.newOutputStream(defaultConfig)) {
            defaults.store(out, "LLM Music Player configuration");
        }
        System.out.println("Created default config at: " + defaultConfig);
        return defaultConfig;
    }

    public static String getApiKey(Properties prop) {
        String key = prop.getProperty(LLM_API_KEY_PROP_NAME, "");
        return key != null && !key.isBlank() ? key.trim() : "";
    }

    public static boolean requiresAuth(Properties prop) {
        String key = getApiKey(prop);
        return !key.isEmpty();
    }
}
