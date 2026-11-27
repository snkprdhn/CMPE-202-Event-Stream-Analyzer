package edu.sjsu.cmpe202.eventstream.cli;

import java.nio.file.Files;
import java.nio.file.Path;

public record CliArguments(Path inputFile, Path outputDirectory) {
    public static CliArguments parse(String[] args) throws CliException {
        Path input = null;
        Path output = Path.of(".");
        boolean outputSeen = false;

        for (int i = 0; i < args.length; i++) {
            String argument = args[i];
            if ("--file".equals(argument)) {
                if (input != null) {
                    throw new CliException("--file can only be provided once");
                }
                input = Path.of(nextValue(args, ++i, "--file"));
            } else if ("--outdir".equals(argument)) {
                if (outputSeen) {
                    throw new CliException("--outdir can only be provided once");
                }
                outputSeen = true;
                output = Path.of(nextValue(args, ++i, "--outdir"));
            } else {
                throw new CliException("unknown argument: " + argument);
            }
        }

        if (input == null) {
            throw new CliException("missing required --file <path> argument");
        }
        if (!Files.exists(input)) {
            throw new CliException("input file does not exist: " + input);
        }
        if (!Files.isRegularFile(input) || !Files.isReadable(input)) {
            throw new CliException("input file is not a readable file: " + input);
        }

        return new CliArguments(input, output);
    }

    private static String nextValue(String[] args, int index, String name) throws CliException {
        if (index >= args.length || args[index].startsWith("--")) {
            throw new CliException("missing value for " + name);
        }
        return args[index];
    }
}

