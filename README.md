# Event Stream Analyzer

For this assignment, I built a command-line program that reads event records from a smart building. It separates sensor readings, device events, and access records, then writes a JSON report for each one. The main idea was to keep each step separate so adding another record type would not mean rewriting the whole program.

## Build and run

You need Java 17 or newer and Maven 3.9 or newer. Gson is used for JSON, and JUnit 5 is used for tests. Maven downloads these dependencies when you build.

From the project folder, run:

```bash
mvn package
java -jar target/analyzer.jar --file examples/events.txt --outdir results
```

To run just the tests:

```bash
mvn test
```

The sample file comes from the assignment. You can replace it with your own input file. If you leave out `--outdir`, the program writes the reports to the current directory.

```bash
java -jar target/analyzer.jar --file examples/events.txt
```

The output files are `sensors.json`, `devices.json`, and `access.json`. All three are created, even when a category has no records. In that case, its file contains `{}`. JSON uses 2-space indentation.

Missing `--file`, missing option values, unknown arguments, and file errors print an error message and return a non-zero exit code. Invalid lines are skipped silently.

## How the results work

Each input line contains space-separated `key=value` fields. Double quotes keep a value with spaces together, like `msg="Heartbeat OK"`. Extra fields are ignored after parsing. The timestamp is read as a field but does not affect any calculations. Broken fields, unmatched quotes, and duplicate keys cause the line to be skipped.

Sensor readings are grouped by sensor name. The report includes count, minimum, median, average, maximum, and population standard deviation. Population standard deviation divides the sum of squared differences by N, then takes the square root. For an even number of readings, the median is the average of the two middle values. Decimal results are rounded to one decimal place, with halfway values rounded away from zero. I used Java's built-in BigDecimal for the calculations so large readings do not overflow. Whole-number results are written without `.0`, following the written rule in the assignment. Calculations use the original values before rounding.

Device events are counted by severity and by device. When a device has a tie for its most common severity, the program chooses the highest one: CRITICAL, ERROR, WARN, then INFO. When device events exist, unused severity levels have a count of zero.

Access records are grouped by door. Decision-time percentiles use the nearest-rank method: sort N durations, then use index `ceil(p / 100 * N) - 1`. This means the 50th percentile can be different from the sensor median. For example, for 12, 20, 45, and 60, the 50th percentile is 20, while the median is 32.5. A user is flagged after at least three denied attempts at the same door. Attempts at different doors are counted separately.

If a line happens to match more than one category, the first valid factory wins: sensor, device, then access. The assignment does not specify this case, so I used a consistent order. Sensor values must be finite numbers. Access durations must fit in a Java integer; the assignment does not specify a separate rule against negative integers.

## Design

I used Factory to validate fields and create the right record object. I used Strategy for parsing, aggregation, and output. `Main.createAnalyzer()` connects the classes, while `EventStreamAnalyzer` handles the processing loop. The code uses regular classes, loops, lists, and maps.

The design explanation and UML diagram are in `docs/design.pdf`.

The JUnit tests cover parsing, classification, all three aggregators, malformed records, empty files, missing categories, JSON formatting, and command-line errors.
