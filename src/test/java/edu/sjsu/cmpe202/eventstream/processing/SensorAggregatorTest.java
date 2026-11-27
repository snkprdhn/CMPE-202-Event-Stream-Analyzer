package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.domain.SensorReading;
import edu.sjsu.cmpe202.eventstream.output.SimpleJson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensorAggregatorTest {
    @Test
    void calculatesBasicStatistics() {
        SensorAggregator aggregator = new SensorAggregator();
        addInt(aggregator, 10);
        addInt(aggregator, 20);
        addInt(aggregator, 30);

        String json = SimpleJson.toJson(aggregator.result());
        assertTrue(json.contains("\"count\": 3"));
        assertTrue(json.contains("\"minimum\": 10,"));
        assertTrue(json.contains("\"median\": 20,"));
        assertTrue(json.contains("\"average\": 20,"));
        assertTrue(json.contains("\"maximum\": 30,"));
    }

    @Test
    void averagesMiddleValuesForEvenMedian() {
        SensorAggregator aggregator = new SensorAggregator();
        addInt(aggregator, 1);
        addInt(aggregator, 2);
        addInt(aggregator, 8);
        addInt(aggregator, 20);

        assertTrue(SimpleJson.toJson(aggregator.result()).contains("\"median\": 5,"));
    }

    @Test
    void usesPopulationStandardDeviation() {
        SensorAggregator aggregator = new SensorAggregator();
        addInt(aggregator, 2);
        addInt(aggregator, 4);
        assertTrue(SimpleJson.toJson(aggregator.result()).contains("\"std_dev\": 1.0"));
    }

    @Test
    void integerReadingsDropPointZeroButStdDevKeepsIt() {
        SensorAggregator aggregator = new SensorAggregator();
        addInt(aggregator, 40);
        addInt(aggregator, 50);

        String json = SimpleJson.toJson(aggregator.result());
        assertTrue(json.contains("\"minimum\": 40,"));
        assertTrue(json.contains("\"median\": 45,"));
        assertTrue(json.contains("\"average\": 45,"));
        assertTrue(json.contains("\"maximum\": 50,"));
        assertTrue(json.contains("\"std_dev\": 5.0"));
    }

    @Test
    void decimalReadingsAlwaysShowOneDecimal() {
        SensorAggregator aggregator = new SensorAggregator();
        aggregator.accept(new SensorReading("temp", 21.5, false));
        aggregator.accept(new SensorReading("temp", 25.0, false));

        String json = SimpleJson.toJson(aggregator.result());
        assertTrue(json.contains("\"minimum\": 21.5,"));
        assertTrue(json.contains("\"median\": 23.3,"));
        assertTrue(json.contains("\"maximum\": 25.0,"));
        assertTrue(json.contains("\"std_dev\": 1.8"));
    }

    @Test
    void oneDecimalReadingMakesWholeSensorDecimal() {
        SensorAggregator aggregator = new SensorAggregator();
        addInt(aggregator, 20);
        aggregator.accept(new SensorReading("temp", 22.0, false));

        String json = SimpleJson.toJson(aggregator.result());
        assertTrue(json.contains("\"minimum\": 20.0,"));
        assertFalse(json.contains("\"minimum\": 20,"));
    }

    private void addInt(SensorAggregator aggregator, double value) {
        aggregator.accept(new SensorReading("temp", value, true));
    }
}
