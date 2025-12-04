package com.logparser.model;

import java.util.Map;

/**
 * Abstract base class for all log types.
 * Part of the Factory Method pattern - this is the Product interface.
 */
public abstract class Log {
    protected String timestamp;
    protected String host;
    protected String rawLine;

    public Log(String rawLine) {
        this.rawLine = rawLine;
    }

    /**
     * Parse the raw log line and extract fields.
     */
    public abstract void parse();

    /**
     * Convert the log to a Map representation for JSON serialization.
     */
    public abstract Map<String, Object> toMap();

    /**
     * Get the type of log (APM, Application, Request).
     */
    public abstract String getType();

    // Common parsing helper methods
    protected String extractValue(String key) {
        String searchKey = key + "=";
        int startIndex = rawLine.indexOf(searchKey);
        if (startIndex == -1) {
            return null;
        }
        startIndex += searchKey.length();
        
        // Check if value is quoted
        if (startIndex < rawLine.length() && rawLine.charAt(startIndex) == '"') {
            int endQuote = rawLine.indexOf('"', startIndex + 1);
            if (endQuote != -1) {
                return rawLine.substring(startIndex + 1, endQuote);
            }
        }
        
        // Find end of value (next space or end of line)
        int endIndex = rawLine.indexOf(' ', startIndex);
        if (endIndex == -1) {
            endIndex = rawLine.length();
        }
        return rawLine.substring(startIndex, endIndex);
    }

    // Getters
    public String getTimestamp() {
        return timestamp;
    }

    public String getHost() {
        return host;
    }

    public String getRawLine() {
        return rawLine;
    }
}

