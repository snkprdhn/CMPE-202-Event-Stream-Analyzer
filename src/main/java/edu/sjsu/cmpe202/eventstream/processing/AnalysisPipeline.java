package edu.sjsu.cmpe202.eventstream.processing;

import edu.sjsu.cmpe202.eventstream.classification.ClassifierChain;
import edu.sjsu.cmpe202.eventstream.input.LineParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class AnalysisPipeline {
    private final LineParser parser;
    private final ClassifierChain classifiers;
    private final RecordHandlerRegistry handlers;

    public AnalysisPipeline(LineParser parser, ClassifierChain classifiers,
                            RecordHandlerRegistry handlers) {
        this.parser = parser;
        this.classifiers = classifiers;
        this.handlers = handlers;
    }

    public void process(Path inputFile) throws IOException {
        // InputStreamReader replaces bad bytes instead of throwing, so one corrupted line can't stop the run
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(inputFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                parser.parse(line)
                        .flatMap(classifiers::classify)
                        .ifPresent(handlers::handle);
            }
        }
    }
}

