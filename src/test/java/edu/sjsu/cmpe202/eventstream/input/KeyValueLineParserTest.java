package edu.sjsu.cmpe202.eventstream.input;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyValueLineParserTest {
    private final KeyValueLineParser parser = new KeyValueLineParser();

    @Test
    void parsesNormalFields() {
        ParsedFields fields = parser.parse("ts=1 sensor=temp reading=21.5").orElseThrow();
        assertEquals("temp", fields.get("sensor"));
        assertEquals("21.5", fields.get("reading"));
    }

    @Test
    void parsesQuotedValuesWithSpaces() {
        ParsedFields fields = parser.parse("ts=1 severity=INFO device=t-1 msg=\"Heartbeat OK\"")
                .orElseThrow();
        assertEquals("Heartbeat OK", fields.get("msg"));
    }

    @Test
    void keepsExtraFields() {
        ParsedFields fields = parser.parse("ts=1 sensor=temp reading=2 unit=C").orElseThrow();
        assertTrue(fields.contains("unit"));
    }

    @Test
    void rejectsUnterminatedQuote() {
        assertTrue(parser.parse("ts=1 msg=\"not finished").isEmpty());
    }

    @Test
    void rejectsMissingEquals() {
        assertTrue(parser.parse("ts=1 broken-token").isEmpty());
    }

    @Test
    void requiresTimestampFirst() {
        assertTrue(parser.parse("sensor=temp reading=2").isEmpty());
        assertTrue(parser.parse("sensor=temp ts=1 reading=2").isEmpty());
    }

    @Test
    void rejectsDuplicateKeysAndTextAfterQuote() {
        assertTrue(parser.parse("ts=1 sensor=a sensor=b reading=2").isEmpty());
        assertTrue(parser.parse("ts=1 msg=\"ok\"junk severity=INFO device=d").isEmpty());
        assertFalse(parser.parse("ts=1 severity=INFO device=d").isEmpty());
    }
}

