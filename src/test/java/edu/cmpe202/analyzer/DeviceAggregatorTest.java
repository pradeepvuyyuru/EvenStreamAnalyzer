package edu.cmpe202.analyzer;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeviceAggregatorTest {
    private final DeviceAggregator aggregator = new DeviceAggregator();

    private JsonObject results() {
        return new Gson().toJsonTree(aggregator.getResults()).getAsJsonObject();
    }

    @Test
    void countsSeverityAndGroupsDevices() {
        aggregator.add(new DeviceEvent("a", "INFO"));
        aggregator.add(new DeviceEvent("a", "INFO"));
        aggregator.add(new DeviceEvent("a", "ERROR"));
        aggregator.add(new DeviceEvent("b", "WARN"));
        JsonObject result = results();
        assertEquals(2, result.getAsJsonObject("by_severity").get("INFO").getAsInt());
        assertEquals(0, result.getAsJsonObject("by_severity").get("CRITICAL").getAsInt());
        JsonObject a = result.getAsJsonObject("by_device").getAsJsonObject("a");
        assertEquals(3, a.get("total").getAsInt());
        assertEquals("INFO", a.get("most_frequent_severity").getAsString());
        assertEquals(1, result.getAsJsonObject("by_device").getAsJsonObject("b").get("total").getAsInt());
    }

    @Test
    void breaksFourWayTieUsingHighestSeverity() {
        for (String severity : new String[]{"INFO", "WARN", "ERROR", "CRITICAL"}) {
            aggregator.add(new DeviceEvent("a", severity));
        }
        assertEquals("CRITICAL", results().getAsJsonObject("by_device")
                .getAsJsonObject("a").get("most_frequent_severity").getAsString());
    }

    @Test
    void breaksTieBetweenErrorAndWarn() {
        aggregator.add(new DeviceEvent("a", "WARN"));
        aggregator.add(new DeviceEvent("a", "ERROR"));
        assertEquals("ERROR", results().getAsJsonObject("by_device")
                .getAsJsonObject("a").get("most_frequent_severity").getAsString());
    }

    @Test
    void emptyDeviceReportIsEmptyObject() {
        assertTrue(aggregator.getResults().isEmpty());
    }
}
