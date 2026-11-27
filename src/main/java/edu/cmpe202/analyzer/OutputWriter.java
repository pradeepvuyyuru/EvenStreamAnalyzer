package edu.cmpe202.analyzer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public interface OutputWriter {
    void write(Path directory, Map<String, Map<String, Object>> reports) throws IOException;
}
