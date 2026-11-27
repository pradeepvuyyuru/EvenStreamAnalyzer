package edu.cmpe202.analyzer;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccessAggregatorTest {
    private final AccessAggregator aggregator = new AccessAggregator();

    private JsonObject door(String name) {
        return new Gson().toJsonTree(aggregator.getResults()).getAsJsonObject().getAsJsonObject(name);
    }

    @Test
    void usesNearestRankRatherThanEvenMedian() {
        for (int time : new int[]{60, 12, 45, 20}) {
            aggregator.add(new AccessRecord("u", "A", "GRANTED", time));
        }
        JsonObject times = door("A").getAsJsonObject("decision_times");
        assertEquals(12, times.get("min").getAsInt());
        assertEquals(20, times.get("50_percentile").getAsInt());
        assertEquals(60, times.get("90_percentile").getAsInt());
        assertEquals(60, times.get("99_percentile").getAsInt());
        assertEquals(60, times.get("max").getAsInt());
    }

    @Test
    void flagsThreeDenialsOnlyAtTheSameDoor() {
        for (int i = 0; i < 3; i++) {
            aggregator.add(new AccessRecord("repeat", "A", "DENIED", 20));
        }
        aggregator.add(new AccessRecord("other", "A", "DENIED", 30));
        aggregator.add(new AccessRecord("other", "A", "DENIED", 40));
        aggregator.add(new AccessRecord("repeat", "B", "DENIED", 10));
        aggregator.add(new AccessRecord("repeat", "A", "GRANTED", 10));
        assertEquals(1, door("A").getAsJsonArray("flagged_users").size());
        assertEquals("repeat", door("A").getAsJsonArray("flagged_users").get(0).getAsString());
        assertTrue(door("B").getAsJsonArray("flagged_users").isEmpty());
        assertEquals(5, door("A").getAsJsonObject("results").get("DENIED").getAsInt());
        assertEquals(1, door("A").getAsJsonObject("results").get("GRANTED").getAsInt());
    }

    @Test
    void handlesSingleAccessAndZeroCountForOtherResult() {
        aggregator.add(new AccessRecord("u", "A", "GRANTED", 12));
        JsonObject times = door("A").getAsJsonObject("decision_times");
        assertEquals(12, times.get("50_percentile").getAsInt());
        assertEquals(12, times.get("99_percentile").getAsInt());
        assertEquals(0, door("A").getAsJsonObject("results").get("DENIED").getAsInt());
    }

    @Test
    void nearestRankWorksForOneHundredValues() {
        for (int i = 100; i >= 1; i--) {
            aggregator.add(new AccessRecord("u", "A", "GRANTED", i));
        }
        JsonObject times = door("A").getAsJsonObject("decision_times");
        assertEquals(50, times.get("50_percentile").getAsInt());
        assertEquals(90, times.get("90_percentile").getAsInt());
        assertEquals(99, times.get("99_percentile").getAsInt());
    }

    @Test
    void emptyAccessReportIsEmptyObject() {
        assertTrue(aggregator.getResults().isEmpty());
    }
}
