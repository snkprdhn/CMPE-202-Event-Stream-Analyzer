package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.domain.EventRecord;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecordHandlerRegistry {
    private final Map<Class<?>, RecordHandler<?>> handlers = new HashMap<>();

    public RecordHandlerRegistry(List<? extends RecordHandler<?>> handlers) {
        for (RecordHandler<?> handler : handlers) {
            this.handlers.put(handler.recordType(), handler);
        }
    }

    public void handle(EventRecord record) {
        RecordHandler<?> handler = handlers.get(record.getClass());
        if (handler != null) {
            deliver(handler, record);
        }
    }

    private static <T extends EventRecord> void deliver(RecordHandler<T> handler, EventRecord record) {
        handler.accept(handler.recordType().cast(record));
    }
}

