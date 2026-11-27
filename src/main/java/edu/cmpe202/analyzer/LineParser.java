package edu.cmpe202.analyzer;

import java.util.Map;

public interface LineParser {
    Map<String, String> parse(String line);
}
