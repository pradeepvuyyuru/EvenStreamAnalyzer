package edu.cmpe202.analyzer;

import java.util.Map;

public interface RecordFactory {
    // Return null when the fields do not describe this record type.
    EventRecord create(Map<String, String> fields);
}
