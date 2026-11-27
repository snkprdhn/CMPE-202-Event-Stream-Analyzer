package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.domain.AccessRecord;
import edu.sjsu.cmpe202.eventstream.domain.AccessResult;
import edu.sjsu.cmpe202.eventstream.output.SimpleJson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessAggregatorTest {
    @Test
    void emptyAggregatorProducesEmptyObject() {
        assertEquals("{}", SimpleJson.toJson(new AccessAggregator().result()));
    }

    @Test
    void calculatesNearestRankPercentiles() {
        AccessAggregator aggregator = new AccessAggregator();
        add(aggregator, "u", 12, AccessResult.GRANTED);
        add(aggregator, "u", 18, AccessResult.GRANTED);
        add(aggregator, "u", 28, AccessResult.DENIED);
        add(aggregator, "u", 30, AccessResult.DENIED);
        add(aggregator, "u", 35, AccessResult.DENIED);

        String json = SimpleJson.toJson(aggregator.result());
        assertTrue(json.contains("\"min\": 12"));
        assertTrue(json.contains("\"50_percentile\": 28"));
        assertTrue(json.contains("\"90_percentile\": 35"));
        assertTrue(json.contains("\"99_percentile\": 35"));
        assertTrue(json.contains("\"max\": 35"));
    }

    @Test
    void nearestRankP50IsNotEvenListMedian() {
        AccessAggregator aggregator = new AccessAggregator();
        add(aggregator, "u", 10, AccessResult.GRANTED);
        add(aggregator, "u", 20, AccessResult.GRANTED);
        add(aggregator, "u", 30, AccessResult.GRANTED);
        add(aggregator, "u", 40, AccessResult.GRANTED);
        String json = SimpleJson.toJson(aggregator.result());
        assertTrue(json.contains("\"50_percentile\": 20"));
        assertFalse(json.contains("\"50_percentile\": 25"));
    }

    @Test
    void flagsUsersAtThreeDeniedAttemptsOnSameDoor() {
        AccessAggregator aggregator = new AccessAggregator();
        add(aggregator, "user-42", 10, AccessResult.DENIED);
        add(aggregator, "user-42", 11, AccessResult.DENIED);
        add(aggregator, "user-42", 12, AccessResult.DENIED);
        add(aggregator, "other", 13, AccessResult.DENIED);

        String json = SimpleJson.toJson(aggregator.result());
        assertTrue(json.contains("\"DENIED\": 4"));
        assertTrue(json.contains("\"user-42\""));
        assertFalse(json.contains("\"other\"\n"));
    }

    private void add(AccessAggregator aggregator, String user, long duration, AccessResult result) {
        aggregator.accept(new AccessRecord(user, "door-A", result, duration));
    }
}

