package com.sharebite.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

/**
 * Appends audit events to logs/sharebite-activity.log using File I/O.
 */
public final class ActivityLogger {
    private static final Path LOG_PATH = Paths.get("logs", "sharebite-activity.log");

    private ActivityLogger() {}

    public static synchronized void log(String actor, String action) {
        try {
            Files.createDirectories(LOG_PATH.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(LOG_PATH, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                bw.write(String.format("[%s] %s — %s%n", LocalDateTime.now(), actor, action));
            }
        } catch (IOException e) {
            System.err.println("ActivityLogger error: " + e.getMessage());
        }
    }
}
