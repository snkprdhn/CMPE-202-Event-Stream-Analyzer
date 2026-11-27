package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.domain.DeviceEvent;
import edu.sjsu.cmpe202.eventstream.domain.Severity;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public class DeviceAggregator implements Aggregator<DeviceEvent> {
    private final Map<Severity, Integer> bySeverity = new EnumMap<>(Severity.class);
    private final Map<String, DeviceStats> byDevice = new TreeMap<>();

    public DeviceAggregator() {
        for (Severity severity : Severity.values()) {
            bySeverity.put(severity, 0);
        }
    }

    @Override
    public Class<DeviceEvent> recordType() {
        return DeviceEvent.class;
    }

    @Override
    public void accept(DeviceEvent record) {
        bySeverity.merge(record.severity(), 1, Integer::sum);
        byDevice.computeIfAbsent(record.device(), key -> new DeviceStats()).add(record.severity());
    }

    @Override
    public String fileName() {
        return "devices.json";
    }

    @Override
    public Map<String, Object> result() {
        if (byDevice.isEmpty()) {
            return Map.of();
        }

        Map<String, Object> severityResult = new LinkedHashMap<>();
        for (Severity severity : Severity.values()) {
            severityResult.put(severity.name(), bySeverity.get(severity));
        }

        Map<String, Object> deviceResult = new LinkedHashMap<>();
        byDevice.forEach((device, stats) -> deviceResult.put(device, stats.output()));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("by_severity", severityResult);
        result.put("by_device", deviceResult);
        return result;
    }

    private static class DeviceStats {
        private final Map<Severity, Integer> counts = new EnumMap<>(Severity.class);
        private int total;

        private DeviceStats() {
            for (Severity severity : Severity.values()) {
                counts.put(severity, 0);
            }
        }

        private void add(Severity severity) {
            counts.merge(severity, 1, Integer::sum);
            total++;
        }

        private Map<String, Object> output() {
            Severity mostFrequent = Severity.CRITICAL;
            int highestCount = -1;
            for (Severity severity : Severity.values()) {
                int count = counts.get(severity);
                if (count > highestCount) {
                    highestCount = count;
                    mostFrequent = severity;
                }
            }
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("total", total);
            result.put("most_frequent_severity", mostFrequent.name());
            return result;
        }
    }
}

