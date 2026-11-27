package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.domain.AccessRecord;
import edu.sjsu.cmpe202.eventstream.domain.AccessResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AccessAggregator implements Aggregator<AccessRecord> {
    private final Map<String, DoorStats> doors = new TreeMap<>();

    @Override
    public Class<AccessRecord> recordType() {
        return AccessRecord.class;
    }

    @Override
    public void accept(AccessRecord record) {
        doors.computeIfAbsent(record.door(), key -> new DoorStats()).add(record);
    }

    @Override
    public String fileName() {
        return "access.json";
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> result = new LinkedHashMap<>();
        doors.forEach((door, stats) -> result.put(door, stats.output()));
        return result;
    }

    private static class DoorStats {
        private final List<Long> durations = new ArrayList<>();
        private final Map<AccessResult, Integer> results = new EnumMap<>(AccessResult.class);
        private final Map<String, Integer> deniedByUser = new TreeMap<>();

        private DoorStats() {
            results.put(AccessResult.GRANTED, 0);
            results.put(AccessResult.DENIED, 0);
        }

        private void add(AccessRecord record) {
            durations.add(record.durationMs());
            results.merge(record.result(), 1, Integer::sum);
            if (record.result() == AccessResult.DENIED) {
                deniedByUser.merge(record.user(), 1, Integer::sum);
            }
        }

        private Map<String, Object> output() {
            List<Long> sorted = new ArrayList<>(durations);
            Collections.sort(sorted);

            Map<String, Object> decisionTimes = new LinkedHashMap<>();
            decisionTimes.put("min", sorted.get(0));
            decisionTimes.put("50_percentile", percentile(sorted, 50));
            decisionTimes.put("90_percentile", percentile(sorted, 90));
            decisionTimes.put("99_percentile", percentile(sorted, 99));
            decisionTimes.put("max", sorted.get(sorted.size() - 1));

            Map<String, Object> resultCounts = new LinkedHashMap<>();
            resultCounts.put("GRANTED", results.get(AccessResult.GRANTED));
            resultCounts.put("DENIED", results.get(AccessResult.DENIED));

            List<String> flagged = deniedByUser.entrySet().stream()
                    .filter(entry -> entry.getValue() >= 3)
                    .map(Map.Entry::getKey)
                    .toList();

            Map<String, Object> output = new LinkedHashMap<>();
            output.put("decision_times", decisionTimes);
            output.put("results", resultCounts);
            output.put("flagged_users", flagged);
            return output;
        }

        private long percentile(List<Long> values, int percentile) {
            int index = (int) Math.ceil(percentile / 100.0 * values.size()) - 1;
            return values.get(index);
        }
    }
}

