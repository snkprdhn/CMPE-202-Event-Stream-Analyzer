package edu.sjsu.cmpe202.eventstream.output;

import edu.sjsu.cmpe202.eventstream.processing.Aggregator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class JsonOutputWriter implements OutputWriter {
    @Override
    public void write(Path outputDirectory, List<? extends Aggregator<?>> aggregators)
            throws IOException {
        Files.createDirectories(outputDirectory);
        for (Aggregator<?> aggregator : aggregators) {
            Path outputFile = outputDirectory.resolve(aggregator.fileName());
            Files.writeString(outputFile, SimpleJson.toJson(aggregator.result()) + System.lineSeparator(),
                    StandardCharsets.UTF_8);
        }
    }
}

