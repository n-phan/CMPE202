package com.logparser;

import com.logparser.strategy.JsonOutputStrategy;

import java.io.IOException;

/**
 * Main application entry point.
 * Parses command-line arguments and runs the log parser.
 * 
 * Usage: java -jar log-parser.jar --file <filename.txt>
 */
public class LogParserApp {
    
    public static void main(String[] args) {
        String inputFile = parseArguments(args);
        
        if (inputFile == null) {
            printUsage();
            System.exit(1);
        }
        
        try {
            LogParser parser = new LogParser(inputFile, new JsonOutputStrategy());
            parser.parse();
            parser.writeOutput();
            
            System.out.println("Log parsing completed successfully!");
            System.out.println("APM logs processed: " + parser.getApmLogCount());
            System.out.println("Application logs processed: " + parser.getApplicationLogCount());
            System.out.println("Request logs processed: " + parser.getRequestLogCount());
            System.out.println("Invalid log entries (skipped): " + parser.getInvalidLogCount());
            System.out.println("\nOutput files created:");
            System.out.println("  - apm.json");
            System.out.println("  - application.json");
            System.out.println("  - request.json");
            
        } catch (IOException e) {
            System.err.println("Error processing log file: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Parse command-line arguments to extract the input filename.
     * 
     * @param args Command-line arguments
     * @return The input filename, or null if not found
     */
    private static String parseArguments(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if ("--file".equals(args[i])) {
                return args[i + 1];
            }
        }
        return null;
    }

    /**
     * Print usage information.
     */
    private static void printUsage() {
        System.out.println("Log Parser Application");
        System.out.println("Usage: java -jar log-parser.jar --file <filename.txt>");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  --file <filename>    Input log file to parse");
    }
}

