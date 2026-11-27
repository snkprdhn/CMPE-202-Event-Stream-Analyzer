package edu.sjsu.cmpe202.eventstream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventStreamAnalyzerIntegrationTest {
    @TempDir
    Path tempDirectory;

    @Test
    void sampleInputProducesExpectedResults() throws Exception {
        Path input = tempDirectory.resolve("events.txt");
        Files.writeString(input, SAMPLE_INPUT);
        Path output = tempDirectory.resolve("out");

        int status = EventStreamAnalyzer.run(new String[]{
                "--file", input.toString(), "--outdir", output.toString()
        }, System.err);

        assertEquals(0, status);
        String sensors = Files.readString(output.resolve("sensors.json"));
        String devices = Files.readString(output.resolve("devices.json"));
        String access = Files.readString(output.resolve("access.json"));
        assertTrue(sensors.contains("\"temperature_celsius\""));
        assertTrue(sensors.contains("\"count\": 2"));
        assertTrue(sensors.contains("\"median\": 23.3"));
        assertTrue(sensors.contains("\"maximum\": 25.0"));
        assertTrue(sensors.contains("\"maximum\": 45,"));
        assertTrue(sensors.contains("\"std_dev\": 0.0"));
        assertTrue(devices.contains("\"thermostat-01\""));
        assertTrue(devices.contains("\"most_frequent_severity\": \"WARN\""));
        assertTrue(devices.contains("\"most_frequent_severity\": \"CRITICAL\""));
        assertTrue(access.contains("\"50_percentile\": 28"));
        assertTrue(access.contains("\"door-B\""));
        assertTrue(access.contains("\"GRANTED\": 1"));
        assertTrue(access.contains("\"DENIED\": 3"));
        assertTrue(access.contains("\"user-42\""));
    }

    @Test
    void emptyInputStillCreatesThreeEmptyFiles() throws Exception {
        Path input = tempDirectory.resolve("empty.txt");
        Files.writeString(input, "");
        Path output = tempDirectory.resolve("empty-output");

        assertEquals(0, EventStreamAnalyzer.run(new String[]{
                "--file", input.toString(), "--outdir", output.toString()
        }, System.err));

        assertEquals("{}" + System.lineSeparator(), Files.readString(output.resolve("sensors.json")));
        assertEquals("{}" + System.lineSeparator(), Files.readString(output.resolve("devices.json")));
        assertEquals("{}" + System.lineSeparator(), Files.readString(output.resolve("access.json")));
    }

    @Test
    void malformedLinesAreSkippedWithoutErrors() throws Exception {
        Path input = tempDirectory.resolve("bad.txt");
        Files.writeString(input, "###CORRUPTED LINE### !!\n"
                + "ts=1 sensor=temp reading=abc\n"
                + "ts=2 severity=DEBUG device=d\n");
        Path output = tempDirectory.resolve("bad-output");
        ByteArrayOutputStream errors = new ByteArrayOutputStream();

        int status = EventStreamAnalyzer.run(new String[]{
                "--file", input.toString(), "--outdir", output.toString()
        }, new PrintStream(errors));

        assertEquals(0, status);
        assertEquals("", errors.toString(StandardCharsets.UTF_8));
        assertEquals("{}" + System.lineSeparator(), Files.readString(output.resolve("sensors.json")));
    }

    @Test
    void invalidUtf8LineIsSkippedAndProcessingContinues() throws Exception {
        Path input = tempDirectory.resolve("bytes.txt");
        byte[] head = "ts=1 sensor=t reading=1\nts=2 ".getBytes(StandardCharsets.UTF_8);
        byte[] tail = "\nts=3 sensor=t reading=3\n".getBytes(StandardCharsets.UTF_8);
        byte[] data = new byte[head.length + 2 + tail.length];
        System.arraycopy(head, 0, data, 0, head.length);
        data[head.length] = (byte) 0xff;
        data[head.length + 1] = (byte) 0xfe;
        System.arraycopy(tail, 0, data, head.length + 2, tail.length);
        Files.write(input, data);
        Path output = tempDirectory.resolve("bytes-output");

        assertEquals(0, EventStreamAnalyzer.run(new String[]{
                "--file", input.toString(), "--outdir", output.toString()
        }, System.err));
        assertTrue(Files.readString(output.resolve("sensors.json")).contains("\"count\": 2"));
    }

    @Test
    void missingFileArgumentReturnsNonzero() {
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        int status = EventStreamAnalyzer.run(new String[0], new PrintStream(errors));
        assertNotEquals(0, status);
        assertTrue(errors.toString(StandardCharsets.UTF_8).contains("missing required --file"));
    }

    @Test
    void nonexistentFileReturnsNonzero() {
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        int status = EventStreamAnalyzer.run(new String[]{
                "--file", tempDirectory.resolve("missing.txt").toString()
        }, new PrintStream(errors));
        assertNotEquals(0, status);
        assertTrue(errors.toString(StandardCharsets.UTF_8).contains("does not exist"));
    }

    @Test
    void invalidOutputDirectoryReturnsNonzero() throws Exception {
        Path input = tempDirectory.resolve("events.txt");
        Path outputFile = tempDirectory.resolve("already-a-file");
        Files.writeString(input, "ts=1 sensor=temp reading=10\n");
        Files.writeString(outputFile, "not a directory");
        ByteArrayOutputStream errors = new ByteArrayOutputStream();

        int status = EventStreamAnalyzer.run(new String[]{
                "--file", input.toString(), "--outdir", outputFile.toString()
        }, new PrintStream(errors));

        assertNotEquals(0, status);
        assertTrue(errors.toString(StandardCharsets.UTF_8).startsWith("Error:"));
    }

    private static final String SAMPLE_INPUT = """
            ts=2024-05-10T08:00:00Z sensor=temperature_celsius device=thermostat-01 reading=21.5
            ts=2024-05-10T08:00:05Z severity=INFO device=thermostat-01 msg="Heartbeat OK"
            ts=2024-05-10T08:00:10Z user=user-42 door=door-A result=DENIED duration_ms=30
            ts=2024-05-10T08:00:15Z sensor=humidity_percent device=hygro-02 reading=45
            ts=2024-05-10T08:00:20Z severity=ERROR device=door-lock-07 msg="Latch jammed" code=E41
            ts=2024-05-10T08:00:25Z user=user-42 door=door-A result=DENIED duration_ms=28
            ts=2024-05-10T08:00:30Z sensor=temperature_celsius device=thermostat-02 reading=25.0
            ts=2024-05-10T08:00:35Z severity=WARN device=thermostat-01 msg="Temp drifting"
            ts=2024-05-10T08:00:40Z user=user-17 door=door-B result=GRANTED duration_ms=12
            ts=2024-05-10T08:00:45Z user=user-42 door=door-A result=DENIED duration_ms=35
            ts=2024-05-10T08:00:50Z ###CORRUPTED LINE### !!!
            ts=2024-05-10T08:00:55Z sensor=temperature_celsius device=thermostat-01 reading=abc
            ts=2024-05-10T08:01:00Z severity=CRITICAL device=door-lock-07 msg="Tamper detected"
            ts=2024-05-10T08:01:05Z user=user-08 door=door-A result=GRANTED duration_ms=18
            """;
}

