package com.mangomart.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads config.properties. A -Dkey=value on the command line always wins. */
public final class ConfigReader {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not read config.properties", e);
        }
    }

    private ConfigReader() { }

    public static String get(String key, String defaultValue) {
        String fromCommandLine = System.getProperty(key);
        if (fromCommandLine != null && !fromCommandLine.isBlank()) {
            return fromCommandLine.trim();
        }
        return PROPS.getProperty(key, defaultValue).trim();
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    public static int getInt(String key, int defaultValue) {
        return Integer.parseInt(get(key, String.valueOf(defaultValue)));
    }

    /** Base URL of the shop, always ending with a slash. */
    public static String baseUrl() {
        String url = get("base.url", "https://anuragknp18.github.io/mango-mart/");
        return url.endsWith("/") ? url : url + "/";
    }
}
