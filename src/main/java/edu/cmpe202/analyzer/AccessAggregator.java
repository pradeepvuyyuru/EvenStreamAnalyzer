package edu.cmpe202.analyzer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AccessAggregator implements Aggregator {
    private final Map<String, List<AccessRecord>> doors = new LinkedHashMap<>();

    @Override
    public String getType() {
        return "access";
    }

    @Override
    public void add(EventRecord record) {
        AccessRecord access = (AccessRecord) record;
        if (!doors.containsKey(access.getDoor())) {
            doors.put(access.getDoor(), new ArrayList<>());
        }
        doors.get(access.getDoor()).add(access);
    }

    @Override
    public Map<String, Object> getResults() {
        Map<String, Object> results = new LinkedHashMap<>();
        for (String door : doors.keySet()) {
            List<Integer> times = new ArrayList<>();
            Map<String, Integer> deniedUsers = new LinkedHashMap<>();
            int granted = 0;
            int denied = 0;
            for (AccessRecord record : doors.get(door)) {
                times.add(record.getDurationMs());
                if (record.getResult().equals("GRANTED")) {
                    granted++;
                } else {
                    denied++;
                    String user = record.getUser();
                    deniedUsers.put(user, deniedUsers.getOrDefault(user, 0) + 1);
                }
            }
            Collections.sort(times);
            Map<String, Object> decisionTimes = new LinkedHashMap<>();
            decisionTimes.put("min", times.get(0));
            decisionTimes.put("50_percentile", percentile(times, 50));
            decisionTimes.put("90_percentile", percentile(times, 90));
            decisionTimes.put("99_percentile", percentile(times, 99));
            decisionTimes.put("max", times.get(times.size() - 1));
            Map<String, Integer> counts = new LinkedHashMap<>();
            counts.put("GRANTED", granted);
            counts.put("DENIED", denied);
            List<String> flaggedUsers = new ArrayList<>();
            for (String user : deniedUsers.keySet()) {
                if (deniedUsers.get(user) >= 3) {
                    flaggedUsers.add(user);
                }
            }
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("decision_times", decisionTimes);
            stats.put("results", counts);
            stats.put("flagged_users", flaggedUsers);
            results.put(door, stats);
        }
        return results;
    }

    private int percentile(List<Integer> sorted, int percent) {
        int index = (int) Math.ceil(percent / 100.0 * sorted.size()) - 1;
        return sorted.get(index);
    }
}
