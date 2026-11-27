package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.domain.EventRecord;

public interface RecordHandler<T extends EventRecord> {
    Class<T> recordType();

    void accept(T record);
}

