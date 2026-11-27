# Event Stream Analyzer - Design

## Problem statement

The application processes a text file containing mixed smart-building events. Each line needs to be parsed and classified as a sensor reading, device event, or access record. Invalid lines should not stop the rest of the file. After all valid records are processed, the program writes three JSON files containing the required summaries.

An important part of the problem is keeping the code open to new event types and file formats. Parsing, classification, aggregation, and output are separate so that a future change does not require rewriting the complete application.

## Pattern selection

### Chain of Responsibility

Classification is implemented as a Chain of Responsibility. `ClassifierChain` owns an ordered list of `RecordClassifier` objects. It asks each classifier to handle the parsed fields, and the first classifier that recognizes a valid record returns a domain object. The current chain order is sensor, device, then access.

This is better than putting all key checks and conversions in one large method. Each record type has different validation rules, and its classifier can be tested by itself. A new record type adds another classifier instead of adding more branches to existing classifier code. The drawback is that the project has several small classes, and the chain order needs to be configured. An unusual line matching two types follows the documented chain order.

### Strategy

The input parser and output writer use the Strategy pattern. `LineParser` describes how a line becomes `ParsedFields`; `KeyValueLineParser` is the current strategy. `OutputWriter` describes how aggregate results are saved; `JsonOutputWriter` is the current strategy.

The simpler alternative would be to parse and write JSON directly inside the main processing loop. That would be shorter at first, but it would mix file-format code with the event rules. The interfaces add some indirection, but they let a JSON Lines parser or CSV writer be introduced without changing the aggregators.

### Handler registry

`RecordHandlerRegistry` maps a domain record class to its aggregator. Once a classifier returns a record, the pipeline gives it to the registry. This avoids a central `instanceof` or `if/else` block. Adding a record type only changes the application wiring.

## Consequences

### Chain of Responsibility

Benefits: each record type keeps its own validation in one small class, so each classifier can be unit tested alone, and a new record type is a new class instead of another branch. Drawbacks: more classes to read, the chain order matters (a line with both `sensor`/`reading` and `severity`/`device` becomes a sensor reading because that classifier comes first), and every line may be tried against every classifier.

### Strategy (LineParser and OutputWriter)

Benefits: file formats can change without touching the aggregators, and the parser can be tested without any aggregation code. Drawbacks: two extra interfaces for a program that only has one format each today, and `OutputWriter` depends on the `Aggregator.result()` map, so a format that needs a different shape (CSV rows) needs a small adapter.

### Handler registry

Benefits: no `instanceof` chain in the pipeline. Drawbacks: the registry uses the exact record class as the key, so a subclass of a record would need its own registration, and a record with no registered handler is dropped silently.

### Overall

The sensor and access aggregators keep every value in memory because the median and nearest-rank percentiles need a sorted list. That is fine for homework-sized files, but a very large stream would need another approach.

## Class diagram

The diagram below (drawn with PlantUML, source in `class-diagram.puml`) shows the main interfaces, implementations and relationships. Notes mark where Chain of Responsibility, Strategy and the registry are used.

## Extensibility review

### Network Logs record type

I would add a `NetworkLog` domain record containing `bytes_in`, `bytes_out`, and `interface`. I would also add `NetworkLogClassifier` and `NetworkLogAggregator`. The only existing class that changes is `ApplicationConfiguration.create()`, where the classifier is added to the chain list and the aggregator is added to the aggregator list that feeds `RecordHandlerRegistry` and the writers. If it requires its own output file, the aggregator supplies the filename and `JsonOutputWriter` already writes every registered aggregate. The existing parser, pipeline, and current aggregators would not change.

### JSON Lines input

I would add `JsonLinesParser implements LineParser`. It would convert each JSON object to the same `ParsedFields` abstraction used by the current classifiers. A CLI option (a small addition to `CliArguments`) could select the format, and `ApplicationConfiguration` would construct the requested parser. The classifier and aggregation classes would remain unchanged.

### CSV output in addition to JSON

I would add `CsvOutputWriter implements OutputWriter`. `ApplicationConfiguration` already holds a list of writers and `EventStreamAnalyzer` runs every one of them, so CSV only needs to be added to that list. If CSV needs flat rows, I would add a small adapter from the format-neutral aggregate maps instead of adding CSV code to the aggregators. Parsing, classification, and record handling would remain unchanged.

## Main behavioral decisions

Sensor output uses half-up rounding to one place. A sensor whose readings were all written as integers gets integer-looking minimum, median, average and maximum when they are whole numbers; a sensor with any decimal reading always shows one decimal. `std_dev` always shows one decimal, as in the assignment example. Duplicate keys make a line malformed. An output directory is created if it is missing. Negative `duration_ms` values are accepted because the assignment defines the field as an integer but does not state that it must be nonnegative.
