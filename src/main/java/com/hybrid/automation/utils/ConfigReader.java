package com.hybrid.automation.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Properties;

/**
 * Thread-safe configuration reader that resolves values in the following precedence:
 * 1. JVM System Properties (-Dkey=value)
 * 2. Environment Variables (dots replaced by underscores, uppercased)
 * 3. src/main/resources/config.properties
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        loadProperties();
    }

    private ConfigReader() {
        // Utility class
    }

    private static void loadProperties() {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Unable to locate " + CONFIG_FILE + " on classpath.");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration from " + CONFIG_FILE, e);
        }
    }

    /**
     * Retrieves a configuration property, checking system properties and environment variables first.
     */
    public static String get(String key) {
        String sysValue = System.getProperty(key);
        if (sysValue != null && !sysValue.isBlank()) {
            return sysValue.trim();
        }

        String envKey = key.replace('.', '_').toUpperCase(Locale.ROOT);
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }

        String propValue = PROPERTIES.getProperty(key);
        if (propValue == null) {
            throw new IllegalArgumentException("Missing required configuration key: " + key);
        }
        return propValue.trim();
    }

    /**
     * Retrieves a configuration property or returns the provided default if absent.
     */
    public static String getOrDefault(String key, String defaultValue) {
        String sysValue = System.getProperty(key);
        if (sysValue != null && !sysValue.isBlank()) {
            return sysValue.trim();
        }

        String envKey = key.replace('.', '_').toUpperCase(Locale.ROOT);
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }

        String propValue = PROPERTIES.getProperty(key);
        return (propValue != null && !propValue.isBlank()) ? propValue.trim() : defaultValue;
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    /**
     * Resolves a relative or absolute path in a cross-platform (Windows/Linux) manner.
     */
    public static Path getPath(String key) {
        String rawPath = get(key);
        return Paths.get(rawPath).toAbsolutePath().normalize();
    }
}
