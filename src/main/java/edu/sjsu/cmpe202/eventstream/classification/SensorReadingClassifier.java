package edu.sjsu.cmpe202.eventstream.classification;

import edu.sjsu.cmpe202.eventstream.domain.SensorReading;
import edu.sjsu.cmpe202.eventstream.input.ParsedFields;

import java.util.Optional;
import java.util.regex.Pattern;

public class SensorReadingClassifier implements RecordClassifier {
    // Double.parseDouble also accepts things like "2.5f" and " 5", so check the format first
    private static final Pattern NUMBER = Pattern.compile("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)([eE][+-]?\\d+)?");

    @Override
    public Optional<SensorReading> classify(ParsedFields fields) {
        if (!fields.contains("sensor") || !fields.contains("reading")) {
            return Optional.empty();
        }
        String sensor = fields.get("sensor");
        if (sensor.isEmpty()) {
            return Optional.empty();
        }
        if (!NUMBER.matcher(fields.get("reading")).matches()) {
            return Optional.empty();
        }
        try {
            double reading = Double.parseDouble(fields.get("reading"));
            if (!Double.isFinite(reading)) {
                return Optional.empty();
            }
            boolean integerLiteral = fields.get("reading").matches("[+-]?\\d+");
            return Optional.of(new SensorReading(sensor, reading, integerLiteral));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}

