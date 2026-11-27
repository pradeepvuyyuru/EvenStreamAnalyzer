package edu.cmpe202.analyzer;

public class SensorReading implements EventRecord {
    private final String sensor;
    private final double reading;

    public SensorReading(String sensor, double reading) {
        this.sensor = sensor;
        this.reading = reading;
    }

    public String getSensor() {
        return sensor;
    }

    public double getReading() {
        return reading;
    }

    @Override
    public String getType() {
        return "sensors";
    }
}
