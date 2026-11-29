package edu.cmpe202.analyzer;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SensorAggregatorTest {
    private final SensorAggregator aggregator = new SensorAggregator();

    private JsonObject stats(String sensor) {
        return new Gson().toJsonTree(aggregator.getResults()).getAsJsonObject().getAsJsonObject(sensor);
    }

    @Test
    void calculatesEvenMedianAverageAndPopulationDeviation() {
        for (double value : new double[]{18.5, 20.5, 21.5, 25}) {
            aggregator.add(new SensorReading("temperature", value));
        }
        JsonObject result = stats("temperature");
        assertEquals(4, result.get("count").getAsInt());
        assertEquals(18.5, result.get("minimum").getAsDouble());
        assertEquals(21, result.get("median").getAsDouble());
        assertEquals(21.4, result.get("average").getAsDouble());
        assertEquals(25, result.get("maximum").getAsDouble());
        assertEquals(2.4, result.get("std_dev").getAsDouble());
    }

    @Test
    void calculatesOddMedianWithUnsortedNegativeValues() {
        for (double value : new double[]{4, -2, 1}) {
            aggregator.add(new SensorReading("x", value));
        }
        assertEquals(1, stats("x").get("median").getAsDouble());
        assertEquals(-2, stats("x").get("minimum").getAsDouble());
        assertEquals(2.4, stats("x").get("std_dev").getAsDouble());
    }

    @Test
    void handlesOneReadingAndSeparateGroups() {
        aggregator.add(new SensorReading("x", 2.3));
        aggregator.add(new SensorReading("y", 9));
        assertEquals(1, stats("x").get("count").getAsInt());
        assertEquals(2.3, stats("x").get("median").getAsDouble());
        assertEquals(0, stats("x").get("std_dev").getAsDouble());
        assertEquals(9, stats("y").get("average").getAsDouble());
    }

    @Test
    void writesWholeResultsWithoutDecimalPoints() {
        aggregator.add(new SensorReading("x", 40));
        aggregator.add(new SensorReading("x", 50));
        assertEquals("40", stats("x").get("minimum").toString());
        assertEquals("45", stats("x").get("average").toString());
        assertEquals("5", stats("x").get("std_dev").toString());
    }

    @Test
    void emptySensorReportIsEmptyObject() {
        assertTrue(aggregator.getResults().isEmpty());
    }

    @Test
    void preservesLargeWholeReadingsInJson() {
        aggregator.add(new SensorReading("x", 1e20));
        JsonObject result = stats("x");
        for (String field : new String[]{"minimum", "median", "average", "maximum"}) {
            assertEquals("100000000000000000000", result.get(field).toString());
        }
        assertEquals(0, result.get("std_dev").getAsDouble());
    }

    @Test
    void averagesVeryLargeReadingsWithoutOverflow() {
        aggregator.add(new SensorReading("x", Double.MAX_VALUE));
        aggregator.add(new SensorReading("x", Double.MAX_VALUE));
        JsonObject result = stats("x");
        assertEquals(Double.MAX_VALUE, result.get("average").getAsDouble());
        assertEquals(Double.MAX_VALUE, result.get("median").getAsDouble());
        assertEquals(0, result.get("std_dev").getAsDouble());
    }

    @Test
    void calculatesLargePopulationDeviationWithoutOverflow() {
        aggregator.add(new SensorReading("x", -1e200));
        aggregator.add(new SensorReading("x", 1e200));
        JsonObject result = stats("x");
        assertEquals(0, result.get("average").getAsDouble());
        assertEquals(0, result.get("median").getAsDouble());
        assertEquals(1e200, result.get("std_dev").getAsDouble());
        assertEquals(-1e200, result.get("minimum").getAsDouble());
        assertEquals(1e200, result.get("maximum").getAsDouble());
    }

    @Test
    void keepsSmallReadingsWhenLargeValuesCancel() {
        aggregator.add(new SensorReading("x", -1e200));
        aggregator.add(new SensorReading("x", 1));
        aggregator.add(new SensorReading("x", 1e200));
        JsonObject result = stats("x");
        assertEquals(0.3, result.get("average").getAsDouble());
        assertEquals(1, result.get("median").getAsDouble());
    }
}
