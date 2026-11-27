package edu.sjsu.cmpe202.eventstream.classification;

import edu.sjsu.cmpe202.eventstream.domain.EventRecord;
import edu.sjsu.cmpe202.eventstream.input.ParsedFields;

import java.util.List;
import java.util.Optional;

public class ClassifierChain {
    private final List<RecordClassifier> classifiers;

    public ClassifierChain(List<RecordClassifier> classifiers) {
        this.classifiers = List.copyOf(classifiers);
    }

    public Optional<EventRecord> classify(ParsedFields fields) {
        for (RecordClassifier classifier : classifiers) {
            Optional<? extends EventRecord> result = classifier.classify(fields);
            if (result.isPresent()) {
                return Optional.of(result.get());
            }
        }
        return Optional.empty();
    }
}
