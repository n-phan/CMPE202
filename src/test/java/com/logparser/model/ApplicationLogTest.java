package com.logparser.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ApplicationLog class.
 */
class ApplicationLogTest {

    @Test
    void testParseInfoLog() {
        String line = "timestamp=2024-02-24T16:22:20Z level=INFO message=\"Scheduled maintenance starting\" host=webserver1";
        ApplicationLog log = new ApplicationLog(line);
        
        assertEquals("2024-02-24T16:22:20Z", log.getTimestamp());
        assertEquals("webserver1", log.getHost());
        assertEquals("INFO", log.getLevel());
        assertEquals("Scheduled maintenance starting", log.getMessage());
    }

    @Test
    void testParseErrorLog() {
        String line = "timestamp=2024-02-24T16:22:35Z level=ERROR message=\"Update process failed\" error_code=5012 host=webserver1";
        ApplicationLog log = new ApplicationLog(line);
        
        assertEquals("ERROR", log.getLevel());
        assertEquals("Update process failed", log.getMessage());
        assertEquals("5012", log.getErrorCode());
    }

    @Test
    void testParseDebugLog() {
        String line = "timestamp=2024-02-24T16:22:50Z level=DEBUG message=\"Retrying update process\" attempt=1 host=webserver1";
        ApplicationLog log = new ApplicationLog(line);
        
        assertEquals("DEBUG", log.getLevel());
        assertEquals("Retrying update process", log.getMessage());
        assertEquals("1", log.getAttempt());
    }

    @Test
    void testParseWarningLog() {
        String line = "timestamp=2024-02-24T16:23:20Z level=WARNING message=\"High memory usage detected\" host=webserver1";
        ApplicationLog log = new ApplicationLog(line);
        
        assertEquals("WARNING", log.getLevel());
        assertEquals("High memory usage detected", log.getMessage());
    }

    @Test
    void testParseLogWithUserId() {
        String line = "timestamp=2024-02-24T16:23:50Z level=INFO message=\"New user registered\" user_id=789 host=webserver2";
        ApplicationLog log = new ApplicationLog(line);
        
        assertEquals("INFO", log.getLevel());
        assertEquals("New user registered", log.getMessage());
        assertEquals("789", log.getUserId());
    }

    @Test
    void testGetType() {
        String line = "timestamp=2024-02-24T16:22:20Z level=INFO message=\"Test\" host=webserver1";
        ApplicationLog log = new ApplicationLog(line);
        
        assertEquals("Application", log.getType());
    }

    @Test
    void testToMap() {
        String line = "timestamp=2024-02-24T16:22:35Z level=ERROR message=\"Update process failed\" error_code=5012 host=webserver1";
        ApplicationLog log = new ApplicationLog(line);
        
        var map = log.toMap();
        assertEquals("2024-02-24T16:22:35Z", map.get("timestamp"));
        assertEquals("webserver1", map.get("host"));
        assertEquals("ERROR", map.get("level"));
        assertEquals("Update process failed", map.get("message"));
        assertEquals("5012", map.get("error_code"));
    }
}

