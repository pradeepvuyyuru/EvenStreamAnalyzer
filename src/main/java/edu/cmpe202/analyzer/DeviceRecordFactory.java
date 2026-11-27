package edu.cmpe202.analyzer;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class DeviceRecordFactory implements RecordFactory {
    public static final List<String> SEVERITIES = Arrays.asList("CRITICAL", "ERROR", "WARN", "INFO");

    @Override
    public EventRecord create(Map<String, String> fields) {
        String device = fields.get("device");
        String severity = fields.get("severity");
        if (device == null || device.isBlank() || !SEVERITIES.contains(severity)) {
            return null;
        }
        return new DeviceEvent(device, severity);
    }
}
