package edu.sjsu.cmpe202.eventstream.classification;

import edu.sjsu.cmpe202.eventstream.domain.AccessRecord;
import edu.sjsu.cmpe202.eventstream.domain.DeviceEvent;
import edu.sjsu.cmpe202.eventstream.domain.EventRecord;
import edu.sjsu.cmpe202.eventstream.domain.SensorReading;
import edu.sjsu.cmpe202.eventstream.input.KeyValueLineParser;
import edu.sjsu.cmpe202.eventstream.input.ParsedFields;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassifierTest {
    private final KeyValueLineParser parser = new KeyValueLineParser();

    @Test
    void classifiesSensorReading() {
        SensorReading reading = new SensorReadingClassifier()
                .classify(fields("ts=1 sensor=humidity reading=45 extra=yes"))
                .orElseThrow();
        assertEquals("humidity", reading.sensor());
        assertEquals(45.0, reading.reading());
        assertTrue(reading.integerLiteral());
    }

    @Test
    void decimalPointMeansNotIntegerLiteral() {
        assertFalse(new SensorReadingClassifier()
                .classify(fields("ts=1 sensor=x reading=25.0")).orElseThrow().integerLiteral());
    }

    @Test
    void rejectsInvalidSensorNumbers() {
        SensorReadingClassifier classifier = new SensorReadingClassifier();
        assertTrue(classifier.classify(fields("ts=1 sensor=x reading=abc")).isEmpty());
        assertTrue(classifier.classify(fields("ts=1 sensor=x reading=NaN")).isEmpty());
        assertTrue(classifier.classify(fields("ts=1 sensor=x reading=Infinity")).isEmpty());
        assertTrue(classifier.classify(fields("ts=1 sensor=x reading=2.5f")).isEmpty());
        assertTrue(classifier.classify(fields("ts=1 sensor=x reading=\" 5\"")).isEmpty());
    }

    @Test
    void classifiesDeviceEvent() {
        DeviceEvent event = new DeviceEventClassifier()
                .classify(fields("ts=1 severity=WARN device=thermostat"))
                .orElseThrow();
        assertEquals("thermostat", event.device());
        assertEquals("WARN", event.severity().name());
    }

    @Test
    void rejectsUnknownSeverity() {
        assertTrue(new DeviceEventClassifier()
                .classify(fields("ts=1 severity=DEBUG device=thermostat")).isEmpty());
    }

    @Test
    void classifiesAccessAndRejectsBadValues() {
        AccessRecordClassifier classifier = new AccessRecordClassifier();
        AccessRecord record = classifier
                .classify(fields("ts=1 user=u1 door=A result=DENIED duration_ms=30"))
                .orElseThrow();
        assertEquals(30, record.durationMs());
        assertTrue(classifier.classify(fields("ts=1 user=u1 door=A result=MAYBE duration_ms=30"))
                .isEmpty());
        assertTrue(classifier.classify(fields("ts=1 user=u1 door=A result=DENIED duration_ms=3.5"))
                .isEmpty());
    }

    @Test
    void classifierChainUsesConfiguredOrder() {
        ClassifierChain chain = new ClassifierChain(List.of(
                new SensorReadingClassifier(), new DeviceEventClassifier(), new AccessRecordClassifier()));
        Optional<EventRecord> result = chain.classify(fields(
                "ts=1 sensor=temp reading=20 severity=ERROR device=d"));
        assertInstanceOf(SensorReading.class, result.orElseThrow());
    }

    private ParsedFields fields(String line) {
        return parser.parse(line).orElseThrow();
    }
}

