package edu.cmpe202.analyzer;

import java.util.Map;

public interface Aggregator {
    String getType();
    void add(EventRecord record);
    Map<String, Object> getResults();
}
