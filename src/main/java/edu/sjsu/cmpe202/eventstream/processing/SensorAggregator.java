package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.domain.SensorReading;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class SensorAggregator implements Aggregator<SensorReading> {
    private final Map<String, List<Double>> readings = new TreeMap<>();
    // sensors that have received at least one reading written with a decimal point
    private final Set<String> hasDecimalReadings = new HashSet<>();

    @Override
    public Class<SensorReading> recordType() {
        return SensorReading.class;
    }

    @Override
    public void accept(SensorReading record) {
        readings.computeIfAbsent(record.sensor(), key -> new ArrayList<>()).add(record.reading());
        if (!record.integerLiteral()) {
            hasDecimalReadings.add(record.sensor());
        }
    }

    @Override
    public String fileName() {
        return "sensors.json";
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> result = new LinkedHashMap<>();
        readings.forEach((sensor, values) ->
                result.put(sensor, calculate(values, !hasDecimalReadings.contains(sensor))));
        return result;
    }

    private Map<String, Object> calculate(List<Double> values, boolean allIntegers) {
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        double sum = values.stream().mapToDouble(Double::doubleValue).sum();
        double average = sum / values.size();
        double median;
        int middle = sorted.size() / 2;
        if (sorted.size() % 2 == 0) {
            median = (sorted.get(middle - 1) + sorted.get(middle)) / 2.0;
        } else {
            median = sorted.get(middle);
        }

        double squaredDifference = 0.0;
        for (double value : values) {
            double difference = value - average;
            squaredDifference += difference * difference;
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("count", values.size());
        stats.put("minimum", rounded(sorted.get(0), allIntegers));
        stats.put("median", rounded(median, allIntegers));
        stats.put("average", rounded(average, allIntegers));
        stats.put("maximum", rounded(sorted.get(sorted.size() - 1), allIntegers));
        stats.put("std_dev", rounded(Math.sqrt(squaredDifference / values.size()), false));
        return stats;
    }

    // dropZero: write 45 instead of 45.0 when the rounded value is a whole number
    private BigDecimal rounded(double value, boolean dropZero) {
        BigDecimal result = BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
        return dropZero ? result.stripTrailingZeros() : result;
    }
}

