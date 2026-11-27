package edu.cmpe202.analyzer;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class RecordClassifierTest {
    private final LineParser parser = new KeyValueParser();
    private final RecordClassifier classifier = new RecordClassifier(Arrays.asList(
            new SensorRecordFactory(), new DeviceRecordFactory(), new AccessRecordFactory()));

    private EventRecord classify(String line) {
        return classifier.classify(parser.parse(line));
    }

    @Test
    void createsSensorWithAnyNameAndIgnoresExtraKeys() {
        SensorReading reading = (SensorReading) classify("ts=now sensor=custom_sensor reading=-2.5 extra=abc");
        assertEquals("custom_sensor", reading.getSensor());
        assertEquals(-2.5, reading.getReading());
    }

    @Test
    void createsDeviceEvent() {
        DeviceEvent event = (DeviceEvent) classify("ts=now severity=ERROR device=lock");
        assertEquals("ERROR", event.getSeverity());
        assertEquals("lock", event.getDevice());
    }

    @Test
    void createsAccessRecord() {
        AccessRecord access = (AccessRecord) classify("ts=now user=u door=A result=GRANTED duration_ms=12");
        assertEquals("u", access.getUser());
        assertEquals("A", access.getDoor());
        assertEquals("GRANTED", access.getResult());
        assertEquals(12, access.getDurationMs());
    }

    @Test
    void rejectsInvalidNumericReadings() {
        for (String value : Arrays.asList("abc", "NaN", "Infinity", "1e309")) {
            assertNull(classify("ts=now sensor=x reading=" + value));
        }
    }

    @Test
    void rejectsMissingRequiredKeys() {
        assertNull(classify("ts=now sensor=x"));
        assertNull(classify("ts=now severity=INFO"));
        assertNull(classify("ts=now user=u door=A result=GRANTED"));
    }

    @Test
    void rejectsInvalidEnumsAndDurations() {
        assertNull(classify("ts=now severity=DEBUG device=x"));
        assertNull(classify("ts=now user=u door=A result=MAYBE duration_ms=12"));
        for (String value : Arrays.asList("abc", "12.5", "2147483648")) {
            assertNull(classify("ts=now user=u door=A result=DENIED duration_ms=" + value));
        }
    }

    @Test
    void skipsUnrecognizedAndMalformedLines() {
        assertNull(classify("ts=now unknown=something"));
        assertNull(classify("ts=now ###CORRUPTED LINE### !!!"));
    }

    @Test
    void usesRegistrationOrderWhenMoreThanOneTypeMatches() {
        EventRecord record = classify("ts=now sensor=x reading=2 severity=INFO device=y");
        assertInstanceOf(SensorReading.class, record);
    }
}
