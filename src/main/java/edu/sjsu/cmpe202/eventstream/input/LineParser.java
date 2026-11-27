package edu.sjsu.cmpe202.eventstream.input;

import java.util.Optional;

public interface LineParser {
    Optional<ParsedFields> parse(String line);
}

