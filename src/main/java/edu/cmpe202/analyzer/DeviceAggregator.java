package edu.cmpe202.analyzer;

import java.util.LinkedHashMap;
import java.util.Map;

public class DeviceAggregator implements Aggregator {
    private final Map<String, Integer> severityCounts = new LinkedHashMap<>();
    private final Map<String, Map<String, Integer>> devices = new LinkedHashMap<>();

    @Override
    public String getType() {
        return "devices";
    }

    @Override
    public void add(EventRecord record) {
        DeviceEvent event = (DeviceEvent) record;
        String severity = event.getSeverity();
        severityCounts.put(severity, severityCounts.getOrDefault(severity, 0) + 1);
        if (!devices.containsKey(event.getDevice())) {
            devices.put(event.getDevice(), new LinkedHashMap<>());
        }
        Map<String, Integer> counts = devices.get(event.getDevice());
        counts.put(severity, counts.getOrDefault(severity, 0) + 1);
    }

    @Override
    public Map<String, Object> getResults() {
        Map<String, Object> results = new LinkedHashMap<>();
        if (devices.isEmpty()) {
            return results;
        }
        Map<String, Object> byDevice = new LinkedHashMap<>();
        for (String device : devices.keySet()) {
            Map<String, Integer> counts = devices.get(device);
            int total = 0;
            int highestCount = 0;
            String mostFrequent = null;
            // Checking highest severity first also handles ties.
            for (String severity : DeviceRecordFactory.SEVERITIES) {
                int count = counts.getOrDefault(severity, 0);
                total += count;
                if (count > highestCount) {
                    highestCount = count;
                    mostFrequent = severity;
                }
            }
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("total", total);
            stats.put("most_frequent_severity", mostFrequent);
            byDevice.put(device, stats);
        }
        Map<String, Integer> bySeverity = new LinkedHashMap<>();
        for (String severity : DeviceRecordFactory.SEVERITIES) {
            bySeverity.put(severity, severityCounts.getOrDefault(severity, 0));
        }
        results.put("by_severity", bySeverity);
        results.put("by_device", byDevice);
        return results;
    }
}
