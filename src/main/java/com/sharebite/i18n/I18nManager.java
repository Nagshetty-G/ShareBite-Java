package com.sharebite.i18n;

import com.sharebite.model.enums.Language;
import com.sharebite.util.ConfigManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

/**
 * Manages UTF-8 ResourceBundles across 6 languages and persists selection via ConfigManager.
 */
public final class I18nManager {
    private static Language currentLanguage = Language.fromCode(ConfigManager.getLanguageCode());
    private static ResourceBundle bundle = loadBundle(currentLanguage);

    private I18nManager() {}

    public static Language getCurrentLanguage() {
        return currentLanguage;
    }

    public static void setLanguage(Language language) {
        if (language == null) return;
        currentLanguage = language;
        bundle = loadBundle(language);
        ConfigManager.setLanguageCode(language.getCode());
    }

    public static ResourceBundle getBundle() {
        return bundle;
    }

    public static String get(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";
        }
    }

    private static ResourceBundle loadBundle(Language language) {
        String resourcePath = "/i18n/messages_" + language.getCode() + ".properties";
        try (InputStream is = I18nManager.class.getResourceAsStream(resourcePath)) {
            if (is != null) {
                return new PropertyResourceBundle(new InputStreamReader(is, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            System.err.println("Failed to load UTF-8 bundle " + resourcePath + ": " + e.getMessage());
        }
        return ResourceBundle.getBundle("i18n.messages", language.toLocale());
    }
}
