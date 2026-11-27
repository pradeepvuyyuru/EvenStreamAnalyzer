package edu.cmpe202.analyzer;

public class DeviceEvent implements EventRecord {
    private final String device;
    private final String severity;

    public DeviceEvent(String device, String severity) {
        this.device = device;
        this.severity = severity;
    }

    public String getDevice() {
        return device;
    }

    public String getSeverity() {
        return severity;
    }

    @Override
    public String getType() {
        return "devices";
    }
}
