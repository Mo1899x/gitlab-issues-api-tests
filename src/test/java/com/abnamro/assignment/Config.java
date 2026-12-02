package com.abnamro.assignment;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class Config {

    private static final Properties PROPERTIES = load();

    private Config() {
    }

    static String get(String name) {
        String value = PROPERTIES.getProperty(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing " + name + " in local.properties");
        }
        return value.strip();
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (Reader in = Files.newBufferedReader(Path.of("local.properties"))) {
            properties.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read local.properties", e);
        }
        return properties;
    }
}