package com.logparser.factory;

import com.logparser.model.APMLog;
import com.logparser.model.ApplicationLog;
import com.logparser.model.Log;
import com.logparser.model.RequestLog;

/**
 * Factory class for creating Log objects.
 * Part of the Factory Method pattern - this is the Creator.
 * Classifies log lines and creates appropriate Log objects.
 */
public class LogFactory {

    /**
     * Log type enumeration for classification.
     */
    public enum LogType {
        APM,
        APPLICATION,
        REQUEST,
        UNKNOWN
    }

    /**
     * Classify a log line into its type based on content.
     * 
     * @param line The raw log line
     * @return The LogType classification
     */
    public LogType classifyLog(String line) {
        if (line == null || line.trim().isEmpty()) {
            return LogType.UNKNOWN;
        }
        
        // APM logs contain "metric=" field
        if (line.contains("metric=")) {
            return LogType.APM;
        }
        
        // Application logs contain "level=" field
        if (line.contains("level=")) {
            return LogType.APPLICATION;
        }
        
        // Request logs contain "request_method=" field
        if (line.contains("request_method=")) {
            return LogType.REQUEST;
        }
        
        return LogType.UNKNOWN;
    }

    /**
     * Create a Log object from a raw log line.
     * Factory Method implementation.
     * 
     * @param line The raw log line
     * @return A concrete Log object, or null if the line cannot be classified
     */
    public Log createLog(String line) {
        LogType type = classifyLog(line);
        
        return switch (type) {
            case APM -> new APMLog(line);
            case APPLICATION -> new ApplicationLog(line);
            case REQUEST -> new RequestLog(line);
            case UNKNOWN -> null;
        };
    }
}

