package edu.cmpe202.analyzer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SensorAggregator implements Aggregator {
    private final Map<String, List<Double>> readings = new LinkedHashMap<>();

    @Override
    public String getType() {
        return "sensors";
    }

    @Override
    public void add(EventRecord record) {
        SensorReading sensor = (SensorReading) record;
        if (!readings.containsKey(sensor.getSensor())) {
            readings.put(sensor.getSensor(), new ArrayList<>());
        }
        readings.get(sensor.getSensor()).add(sensor.getReading());
    }

    @Override
    public Map<String, Object> getResults() {
        Map<String, Object> results = new LinkedHashMap<>();
        for (String sensor : readings.keySet()) {
            List<Double> values = new ArrayList<>(readings.get(sensor));
            Collections.sort(values);
            int count = values.size();
            double sum = 0;
            for (double value : values) {
                sum += value;
            }
            double average = sum / count;
            double median = values.get(count / 2);
            if (count % 2 == 0) {
                median = (values.get(count / 2 - 1) + values.get(count / 2)) / 2;
            }
            double squaredDifferences = 0;
            for (double value : values) {
                double difference = value - average;
                squaredDifferences += difference * difference;
            }
            double stdDev = Math.sqrt(squaredDifferences / count);
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", count);
            stats.put("minimum", round(values.get(0)));
            stats.put("median", round(median));
            stats.put("average", round(average));
            stats.put("maximum", round(values.get(count - 1)));
            stats.put("std_dev", round(stdDev));
            results.put(sensor, stats);
        }
        return results;
    }

    private Number round(double value) {
        double rounded = Math.round(value * 10) / 10.0;
        if (rounded >= Long.MIN_VALUE && rounded < Long.MAX_VALUE && rounded == Math.rint(rounded)) {
            return (long) rounded;
        }
        return rounded;
    }
}
