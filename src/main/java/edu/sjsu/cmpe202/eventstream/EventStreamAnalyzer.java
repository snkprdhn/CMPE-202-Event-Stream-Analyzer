package edu.sjsu.cmpe202.eventstream;

import edu.sjsu.cmpe202.eventstream.cli.CliArguments;
import edu.sjsu.cmpe202.eventstream.cli.CliException;
import edu.sjsu.cmpe202.eventstream.config.ApplicationConfiguration;
import edu.sjsu.cmpe202.eventstream.output.OutputWriter;

import java.io.IOException;
import java.io.PrintStream;

public final class EventStreamAnalyzer {
    private EventStreamAnalyzer() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.err));
    }

    public static int run(String[] args, PrintStream errorStream) {
        try {
            CliArguments cli = CliArguments.parse(args);
            ApplicationConfiguration app = ApplicationConfiguration.create();
            app.pipeline().process(cli.inputFile());
            for (OutputWriter writer : app.writers()) {
                writer.write(cli.outputDirectory(), app.aggregators());
            }
            return 0;
        } catch (CliException e) {
            errorStream.println("Error: " + e.getMessage());
            return 2;
        } catch (IOException e) {
            errorStream.println("Error: could not read input or write output (" + e.getMessage() + ")");
            return 3;
        }
    }
}

