package edu.cmpe202.analyzer;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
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
            // BigDecimal keeps large readings from overflowing during calculations.
            BigDecimal sum = BigDecimal.ZERO;
            for (double value : values) {
                sum = sum.add(BigDecimal.valueOf(value));
            }
            BigDecimal size = BigDecimal.valueOf(count);
            BigDecimal average = sum.divide(size, MathContext.DECIMAL128);
            BigDecimal median = BigDecimal.valueOf(values.get(count / 2));
            if (count % 2 == 0) {
                BigDecimal lower = BigDecimal.valueOf(values.get(count / 2 - 1));
                median = lower.add(median).divide(BigDecimal.valueOf(2));
            }
            BigDecimal squaredDifferences = BigDecimal.ZERO;
            for (double value : values) {
                BigDecimal difference = BigDecimal.valueOf(value).subtract(average);
                squaredDifferences = squaredDifferences.add(difference.multiply(difference));
            }
            BigDecimal variance = squaredDifferences.divide(size, MathContext.DECIMAL128);
            BigDecimal stdDev = variance.sqrt(MathContext.DECIMAL128);
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", count);
            stats.put("minimum", round(BigDecimal.valueOf(values.get(0))));
            stats.put("median", round(median));
            stats.put("average", round(average));
            stats.put("maximum", round(BigDecimal.valueOf(values.get(count - 1))));
            stats.put("std_dev", round(stdDev));
            results.put(sensor, stats);
        }
        return results;
    }

    private Number round(BigDecimal value) {
        BigDecimal rounded = value.setScale(1, RoundingMode.HALF_UP);
        if (rounded.stripTrailingZeros().scale() <= 0) {
            return rounded.toBigIntegerExact();
        }
        return rounded;
    }
}
