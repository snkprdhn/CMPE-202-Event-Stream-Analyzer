# Event Stream Analyzer

This is a Java command-line program for the CMPE 202 event stream assignment. It reads one event file, skips bad lines, and writes separate summaries for sensor readings, device events, and access records.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer

## Build and test

```bash
mvn clean test
mvn package
```

The second command creates `target/analyzer.jar`.

On macOS, Homebrew may install Java 17 as a keg-only package. If `java` is not on the shell path, the equivalent command is `/opt/homebrew/opt/openjdk@17/bin/java`.

## Run

```bash
java -jar target/analyzer.jar --file events.txt
java -jar target/analyzer.jar --file events.txt --outdir results/
```

`sample-events.txt` contains the sample records from the assignment and can be used in place of `events.txt`.

`--file` is required. `--outdir` is optional and defaults to the current directory. A missing input file or an invalid command-line argument prints an error and returns a nonzero exit code.

The program always creates:

- `sensors.json`
- `devices.json`
- `access.json`

If there are no records for one type, that file contains `{}`. JSON uses two-space indentation.

## Input notes

Each line starts with `ts` and then contains space-separated `key=value` fields. Quoted values may contain spaces. Escaped quotes are not supported because they are outside the assignment requirements.

Bad lines are skipped without stopping the program. This includes missing fields, unknown severity/result values, invalid numbers, duplicate keys, and broken quotes. Extra fields on a valid line are ignored by the classifier.

## Calculation rules

- Sensor median uses the middle value for an odd count and the average of the two middle values for an even count.
- Sensor standard deviation is the population standard deviation, so it divides by N.
- Sensor results are rounded to one decimal with half-up rounding. If every reading for a sensor was written as an integer (`45`), minimum, median, average and maximum are written without `.0` when they are whole numbers (`45`). If any reading for that sensor has a decimal point (`25.0`), those four always show one decimal. `std_dev` always shows one decimal (`5.0`).
- Access percentiles use nearest rank. For N sorted values, percentile `p` is at index `ceil(p / 100 * N) - 1` using a zero-based index.
- The access 50th percentile is not the same calculation as the sensor median for an even number of values.
- A device severity tie is resolved in this order: CRITICAL, ERROR, WARN, INFO.
- An access user is flagged after at least three denied attempts at the same door.

## Design

The main pieces are separated into parsing, classification, processing, and output packages. Classification uses a Chain of Responsibility. Input and output use Strategy interfaces. The handler registry connects record classes to aggregators so the pipeline does not need a large `if/else` chain.

The submitted design document is in [`docs/design.pdf`](docs/design.pdf), with editable notes and UML source next to it.

