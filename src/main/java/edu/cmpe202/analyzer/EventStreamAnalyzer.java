package edu.cmpe202.analyzer;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EventStreamAnalyzer {
    private final LineParser parser;
    private final RecordClassifier classifier;
    private final List<Aggregator> aggregators;
    private final OutputWriter writer;

    public EventStreamAnalyzer(LineParser parser, RecordClassifier classifier,
                               List<Aggregator> aggregators, OutputWriter writer) {
        this.parser = parser;
        this.classifier = classifier;
        this.aggregators = aggregators;
        this.writer = writer;
    }

    public void analyze(Path input, Path outputDirectory) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                EventRecord record = classifier.classify(parser.parse(line));
                if (record == null) {
                    continue;
                }
                for (Aggregator aggregator : aggregators) {
                    if (aggregator.getType().equals(record.getType())) {
                        aggregator.add(record);
                        break;
                    }
                }
            }
        }
        Map<String, Map<String, Object>> reports = new LinkedHashMap<>();
        for (Aggregator aggregator : aggregators) {
            reports.put(aggregator.getType(), aggregator.getResults());
        }
        writer.write(outputDirectory, reports);
    }
}
