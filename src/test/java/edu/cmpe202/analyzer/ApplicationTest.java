package edu.cmpe202.analyzer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ApplicationTest {
    @TempDir
    Path temp;

    private JsonObject read(Path path) throws Exception {
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }

    @Test
    void processesAllTypesAndSkipsBadLines() throws Exception {
        Path input = temp.resolve("events.txt");
        Files.writeString(input, """
                ts=now sensor=temperature reading=20
                ts=now sensor=temperature reading=abc
                ts=now ###CORRUPTED LINE### !!!
                ts=now severity=INFO device=thermostat msg="Heartbeat OK"
                ts=now user=u door=A result=DENIED duration_ms=20
                """);
        Path output = temp.resolve("nested/results");
        assertEquals(0, Main.run(new String[]{"--file", input.toString(), "--outdir", output.toString()}));
        assertEquals(1, read(output.resolve("sensors.json")).getAsJsonObject("temperature").get("count").getAsInt());
        assertEquals(1, read(output.resolve("devices.json")).getAsJsonObject("by_severity").get("INFO").getAsInt());
        assertEquals(1, read(output.resolve("access.json")).getAsJsonObject("A").getAsJsonObject("results").get("DENIED").getAsInt());
        String json = Files.readString(output.resolve("sensors.json"));
        assertTrue(json.contains("\n  \"temperature\": {"));
        assertTrue(json.contains("\n    \"count\": 1"));
    }

    @Test
    void writesThreeEmptyObjectsForEmptyOrInvalidInput() throws Exception {
        for (String content : new String[]{"", "garbage\n"}) {
            Path input = temp.resolve("empty.txt");
            Files.writeString(input, content);
            Path output = temp.resolve("output");
            Main.createAnalyzer().analyze(input, output);
            for (String name : new String[]{"sensors", "devices", "access"}) {
                assertEquals("{}", Files.readString(output.resolve(name + ".json")).trim());
            }
        }
    }

    @Test
    void writesEmptyReportsForTypesNotPresent() throws Exception {
        Path input = temp.resolve("sensors.txt");
        Files.writeString(input, "ts=now sensor=x reading=5");
        Path output = temp.resolve("out");
        Main.createAnalyzer().analyze(input, output);
        assertFalse(read(output.resolve("sensors.json")).isEmpty());
        assertTrue(read(output.resolve("devices.json")).isEmpty());
        assertTrue(read(output.resolve("access.json")).isEmpty());
    }

    @Test
    void reportsMissingFileArgument() {
        assertError(new String[]{}, "Missing required --file");
    }

    @Test
    void reportsNonexistentFile() {
        assertError(new String[]{"--file", temp.resolve("missing.txt").toString()}, "Input file does not exist");
    }

    @Test
    void reportsMissingOptionValuesAndUnknownArguments() {
        assertError(new String[]{"--file"}, "Missing value for --file");
        assertError(new String[]{"--file", "--outdir", "out"}, "Missing value for --file");
        assertError(new String[]{"--other"}, "Unknown argument");
        assertError(new String[]{"--outdir"}, "Missing value for --outdir");
    }

    @Test
    void reportsOutputPathThatIsAFile() throws Exception {
        Path input = temp.resolve("input.txt");
        Path output = temp.resolve("output.txt");
        Files.writeString(input, "");
        Files.writeString(output, "existing");
        assertError(new String[]{"--file", input.toString(), "--outdir", output.toString()}, "Error:");
    }

    private void assertError(String[] args, String message) {
        PrintStream original = System.err;
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        try {
            System.setErr(new PrintStream(errors));
            assertEquals(1, Main.run(args));
        } finally {
            System.setErr(original);
        }
        assertTrue(errors.toString().contains(message));
    }
}
