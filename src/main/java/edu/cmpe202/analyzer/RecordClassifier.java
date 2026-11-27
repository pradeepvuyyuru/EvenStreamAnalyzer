package edu.cmpe202.analyzer;

import java.util.List;
import java.util.Map;

public class RecordClassifier {
    private final List<RecordFactory> factories;

    public RecordClassifier(List<RecordFactory> factories) {
        this.factories = factories;
    }

    public EventRecord classify(Map<String, String> fields) {
        if (fields == null) {
            return null;
        }
        for (RecordFactory factory : factories) {
            EventRecord record = factory.create(fields);
            if (record != null) {
                return record;
            }
        }
        return null;
    }
}
