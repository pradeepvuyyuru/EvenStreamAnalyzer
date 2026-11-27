package edu.cmpe202.analyzer;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class KeyValueParserTest {
    private final LineParser parser = new KeyValueParser();

    @Test
    void parsesRegularFields() {
        Map<String, String> fields = parser.parse("ts=now sensor=temperature reading=21.5");
        assertEquals("now", fields.get("ts"));
        assertEquals("temperature", fields.get("sensor"));
        assertEquals("21.5", fields.get("reading"));
    }

    @Test
    void keepsSpacesInsideQuotes() {
        Map<String, String> fields = parser.parse("ts=now device=lock severity=INFO msg=\"Heartbeat OK\"");
        assertEquals("Heartbeat OK", fields.get("msg"));
        assertEquals("INFO", fields.get("severity"));
    }

    @Test
    void handlesTabsAndExtraSpaces() {
        assertEquals("4", parser.parse("  ts=now\t sensor=x   reading=4  ").get("reading"));
    }

    @Test
    void rejectsUnclosedQuotes() {
        assertNull(parser.parse("ts=now sensor=x reading=4 msg=\"unfinished"));
    }

    @Test
    void rejectsCorruptedTextEvenAfterValidFields() {
        assertNull(parser.parse("ts=now sensor=x reading=4 ###CORRUPTED LINE### !!!"));
        assertNull(parser.parse("garbage ts=now sensor=x reading=4"));
    }

    @Test
    void rejectsBlankLines() {
        assertNull(parser.parse(""));
        assertNull(parser.parse(" \t "));
    }

    @Test
    void rejectsMissingSeparatorsAndDuplicateKeys() {
        assertNull(parser.parse("ts=now msg=\"OK\"severity=INFO device=x"));
        assertNull(parser.parse("ts=now sensor=x reading=4 reading=5"));
    }

    @Test
    void acceptsEqualsInsideValuesAndEmptyMessages() {
        Map<String, String> fields = parser.parse("ts=now token=a=b msg=\"\"");
        assertEquals("a=b", fields.get("token"));
        assertEquals("", fields.get("msg"));
    }
}
