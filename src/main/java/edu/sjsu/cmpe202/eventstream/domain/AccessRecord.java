package edu.sjsu.cmpe202.eventstream.domain;

public record AccessRecord(String user, String door, AccessResult result, long durationMs)
        implements EventRecord {
}

