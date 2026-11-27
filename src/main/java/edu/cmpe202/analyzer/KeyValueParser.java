package edu.cmpe202.analyzer;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class KeyValueParser implements LineParser {
    private static final Pattern FIELD = Pattern.compile("([^\\s=\"]+)=(\"[^\"]*\"|[^\\s\"]+)");

    @Override
    public Map<String, String> parse(String line) {
        Map<String, String> fields = new LinkedHashMap<>();
        Matcher matcher = FIELD.matcher(line);
        int end = 0;

        while (matcher.find()) {
            String gap = line.substring(end, matcher.start());
            if (!gap.isBlank() || (end > 0 && gap.isEmpty())) {
                return null;
            }
            String key = matcher.group(1);
            String value = matcher.group(2);
            if (value.startsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }
            if (fields.containsKey(key)) {
                return null;
            }
            fields.put(key, value);
            end = matcher.end();
        }

        if (fields.isEmpty() || !line.substring(end).isBlank()) {
            return null;
        }
        return fields;
    }
}
