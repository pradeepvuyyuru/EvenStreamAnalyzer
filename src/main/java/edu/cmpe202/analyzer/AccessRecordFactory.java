package edu.cmpe202.analyzer;

import java.util.Map;

public class AccessRecordFactory implements RecordFactory {
    @Override
    public EventRecord create(Map<String, String> fields) {
        String user = fields.get("user");
        String door = fields.get("door");
        String result = fields.get("result");
        String duration = fields.get("duration_ms");
        if (user == null || user.isBlank() || door == null || door.isBlank() || duration == null) {
            return null;
        }
        if (!"GRANTED".equals(result) && !"DENIED".equals(result)) {
            return null;
        }
        try {
            return new AccessRecord(user, door, result, Integer.parseInt(duration));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
