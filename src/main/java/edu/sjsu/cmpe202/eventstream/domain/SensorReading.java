package edu.sjsu.cmpe202.eventstream.domain;

/**
 * integerLiteral is true when the reading was written without a decimal point or exponent
 * (45, not 45.0). The output format depends on it.
 */
public record SensorReading(String sensor, double reading, boolean integerLiteral)
        implements EventRecord {
}
