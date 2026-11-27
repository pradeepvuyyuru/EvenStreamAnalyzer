package edu.cmpe202.analyzer;

import java.util.Map;

public class SensorRecordFactory implements RecordFactory {
    @Override
    public EventRecord create(Map<String, String> fields) {
        String sensor = fields.get("sensor");
        String reading = fields.get("reading");
        if (sensor == null || sensor.isBlank() || reading == null || reading.isBlank()) {
            return null;
        }
        try {
            double value = Double.parseDouble(reading);
            if (!Double.isFinite(value)) {
                return null;
            }
            return new SensorReading(sensor, value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
