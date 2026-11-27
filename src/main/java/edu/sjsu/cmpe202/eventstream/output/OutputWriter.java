package edu.sjsu.cmpe202.eventstream.output;

import edu.sjsu.cmpe202.eventstream.processing.Aggregator;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface OutputWriter {
    void write(Path outputDirectory, List<? extends Aggregator<?>> aggregators) throws IOException;
}

