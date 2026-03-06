package com.vibe.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads application configuration from config.properties.
 * Place config.properties in WEB-INF/classes/ (not committed to git).
 */
public class AppConfig {

    private static final Properties props = new Properties();
    private static boolean loaded = false;

    static {
        try (InputStream in = AppConfig.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in != null) {
                props.load(in);
                loaded = true;
            } else {
                System.err.println("[AppConfig] WARNING: config.properties not found. " +
                        "Copy config.properties.template to config.properties and fill in your values.");
            }
        } catch (IOException e) {
            System.err.println("[AppConfig] Failed to load config: " + e.getMessage());
        }
    }

    public static String get(String key) {
        return props.getProperty(key, "");
    }

    public static String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(props.getProperty(key));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static boolean isLoaded() {
        return loaded;
    }
}
