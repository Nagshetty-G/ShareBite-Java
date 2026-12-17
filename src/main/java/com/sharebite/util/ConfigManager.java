package com.sharebite.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Reads and writes user preferences (language, theme) to config/config.properties using File I/O.
 */
public final class ConfigManager {
    private static final Path CONFIG_PATH = Paths.get("config", "config.properties");
    private static final Properties PROPS = new Properties();

    static {
        load();
    }

    private ConfigManager() {}

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
                PROPS.load(in);
            } catch (IOException e) {
                System.err.println("Could not load config.properties: " + e.getMessage());
            }
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (OutputStream out = Files.newOutputStream(CONFIG_PATH)) {
                PROPS.store(out, "ShareBite User Configuration");
            }
        } catch (IOException e) {
            System.err.println("Could not save config.properties: " + e.getMessage());
        }
    }

    public static String getLanguageCode() {
        return PROPS.getProperty("language", "en");
    }

    public static void setLanguageCode(String code) {
        PROPS.setProperty("language", code);
        save();
    }

    public static boolean isDarkMode() {
        return Boolean.parseBoolean(PROPS.getProperty("darkMode", "false"));
    }

    public static void setDarkMode(boolean darkMode) {
        PROPS.setProperty("darkMode", Boolean.toString(darkMode));
        save();
    }
}
