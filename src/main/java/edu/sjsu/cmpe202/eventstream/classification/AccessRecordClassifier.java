package edu.sjsu.cmpe202.eventstream.classification;

import edu.sjsu.cmpe202.eventstream.domain.AccessRecord;
import edu.sjsu.cmpe202.eventstream.domain.AccessResult;
import edu.sjsu.cmpe202.eventstream.input.ParsedFields;

import java.util.Optional;

public class AccessRecordClassifier implements RecordClassifier {
    @Override
    public Optional<AccessRecord> classify(ParsedFields fields) {
        if (!fields.contains("user") || !fields.contains("door")
                || !fields.contains("result") || !fields.contains("duration_ms")) {
            return Optional.empty();
        }
        if (fields.get("user").isEmpty() || fields.get("door").isEmpty()) {
            return Optional.empty();
        }
        try {
            AccessResult result = AccessResult.valueOf(fields.get("result"));
            long duration = Long.parseLong(fields.get("duration_ms"));
            return Optional.of(new AccessRecord(fields.get("user"), fields.get("door"), result, duration));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}

