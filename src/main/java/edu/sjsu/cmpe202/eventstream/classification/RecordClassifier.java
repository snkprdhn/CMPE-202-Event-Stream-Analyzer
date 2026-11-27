package edu.sjsu.cmpe202.eventstream.classification;

import edu.sjsu.cmpe202.eventstream.domain.EventRecord;
import edu.sjsu.cmpe202.eventstream.input.ParsedFields;

import java.util.Optional;

public interface RecordClassifier {
    Optional<? extends EventRecord> classify(ParsedFields fields);
}

