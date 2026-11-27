package edu.sjsu.cmpe202.eventstream.domain;

public record DeviceEvent(String device, Severity severity) implements EventRecord {
}

