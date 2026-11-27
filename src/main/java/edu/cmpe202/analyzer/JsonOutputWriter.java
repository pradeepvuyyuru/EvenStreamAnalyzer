package edu.cmpe202.analyzer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class JsonOutputWriter implements OutputWriter {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    @Override
    public void write(Path directory, Map<String, Map<String, Object>> reports) throws IOException {
        Files.createDirectories(directory);
        for (String type : reports.keySet()) {
            Path file = directory.resolve(type + ".json");
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                gson.toJson(reports.get(type), writer);
                writer.write(System.lineSeparator());
            }
        }
    }
}
