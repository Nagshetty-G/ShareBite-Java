package com.sharebite.util;

import com.sharebite.model.Exportable;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * File I/O utility for exporting Exportable reports to CSV and importing donor CSV rows.
 */
public final class CsvUtil {

    private CsvUtil() {}

    public static void exportToCsv(List<? extends Exportable> items, Path targetFile) throws IOException {
        if (targetFile.getParent() != null) {
            Files.createDirectories(targetFile.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
            if (!items.isEmpty()) {
                writer.write(items.get(0).csvHeader());
                writer.newLine();
                for (Exportable item : items) {
                    writer.write(item.toCsvRow());
                    writer.newLine();
                }
            }
        }
    }

    public static List<String[]> importCsvRows(Path csvPath) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                if (!line.isBlank()) {
                    rows.add(line.split(","));
                }
            }
        }
        return rows;
    }
}
