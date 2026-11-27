package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.domain.EventRecord;

import java.util.Map;

public interface Aggregator<T extends EventRecord> extends RecordHandler<T> {
    String fileName();

    Map<String, Object> result();
}

