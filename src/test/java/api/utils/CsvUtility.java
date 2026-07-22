package api.utils;

import api.exceptions.TestDataException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CsvUtility {

    private CsvUtility() {
    }

    public static List<Map<String, String>> readCsvFromClasspath(String resourcePath) {
        String content = FileUtility.readClasspathResourceAsString(resourcePath);
        String[] lines = content.split("\\R");

        if (lines.length == 0 || lines[0].trim().isEmpty()) {
            throw new TestDataException("CSV file is empty: " + resourcePath);
        }

        String[] headers = splitCsvLine(lines[0]);
        List<Map<String, String>> rows = new ArrayList<>();

        for (int lineIndex = 1; lineIndex < lines.length; lineIndex++) {
            if (lines[lineIndex].trim().isEmpty()) {
                continue;
            }

            String[] values = splitCsvLine(lines[lineIndex]);

            Map<String, String> row = new LinkedHashMap<>();

            for (int index = 0; index < headers.length; index++) {
                String value = index < values.length ? values[index] : "";
                row.put(headers[index].trim(), value.trim());
            }

            rows.add(row);
        }

        return rows;
    }

    private static String[] splitCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();
        boolean insideQuotes = false;

        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);

            if (character == '"') {
                insideQuotes = !insideQuotes;
                continue;
            }

            if (character == ',' && !insideQuotes) {
                values.add(currentValue.toString());
                currentValue.setLength(0);
                continue;
            }

            currentValue.append(character);
        }

        values.add(currentValue.toString());

        return values.toArray(new String[0]);
    }
}
