package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.domain.DeviceEvent;
import edu.sjsu.cmpe202.eventstream.domain.Severity;
import edu.sjsu.cmpe202.eventstream.output.SimpleJson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeviceAggregatorTest {
    @Test
    void emptyAggregatorProducesEmptyObject() {
        assertEquals("{}", SimpleJson.toJson(new DeviceAggregator().result()));
    }

    @Test
    void countsSeverityAndDevices() {
        DeviceAggregator aggregator = new DeviceAggregator();
        aggregator.accept(new DeviceEvent("door", Severity.ERROR));
        aggregator.accept(new DeviceEvent("door", Severity.ERROR));
        aggregator.accept(new DeviceEvent("thermostat", Severity.INFO));

        String json = SimpleJson.toJson(aggregator.result());
        assertTrue(json.contains("\"ERROR\": 2"));
        assertTrue(json.contains("\"INFO\": 1"));
        assertTrue(json.contains("\"total\": 2"));
    }

    @Test
    void tieUsesHighestSeverity() {
        DeviceAggregator aggregator = new DeviceAggregator();
        aggregator.accept(new DeviceEvent("d", Severity.INFO));
        aggregator.accept(new DeviceEvent("d", Severity.WARN));
        aggregator.accept(new DeviceEvent("d", Severity.ERROR));

        assertTrue(SimpleJson.toJson(aggregator.result())
                .contains("\"most_frequent_severity\": \"ERROR\""));
    }
}

