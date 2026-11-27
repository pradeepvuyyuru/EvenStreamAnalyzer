package edu.cmpe202.analyzer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        System.exit(run(args));
    }

    public static int run(String[] args) {
        try {
            Path input = null;
            Path output = Path.of(".");
            for (int i = 0; i < args.length; i++) {
                String option = args[i];
                if (!option.equals("--file") && !option.equals("--outdir")) {
                    throw new IllegalArgumentException("Unknown argument: " + option);
                }
                if (i + 1 >= args.length || args[i + 1].startsWith("--") || args[i + 1].isBlank()) {
                    throw new IllegalArgumentException("Missing value for " + option);
                }
                Path value = Path.of(args[++i]);
                if (option.equals("--file")) {
                    input = value;
                } else {
                    output = value;
                }
            }
            if (input == null) {
                throw new IllegalArgumentException("Missing required --file argument.");
            }
            if (!Files.isRegularFile(input)) {
                throw new IllegalArgumentException("Input file does not exist or is not a regular file: " + input);
            }
            createAnalyzer().analyze(input, output);
            return 0;
        } catch (IllegalArgumentException | IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.err.println("Usage: java -jar analyzer.jar --file <filename.txt> [--outdir <directory>]");
            return 1;
        }
    }

    public static EventStreamAnalyzer createAnalyzer() {
        RecordClassifier classifier = new RecordClassifier(Arrays.asList(
                new SensorRecordFactory(), new DeviceRecordFactory(), new AccessRecordFactory()));
        return new EventStreamAnalyzer(new KeyValueParser(), classifier,
                Arrays.asList(new SensorAggregator(), new DeviceAggregator(), new AccessAggregator()),
                new JsonOutputWriter());
    }
}
