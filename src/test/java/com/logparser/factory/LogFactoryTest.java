package com.logparser.factory;

import com.logparser.model.APMLog;
import com.logparser.model.ApplicationLog;
import com.logparser.model.Log;
import com.logparser.model.RequestLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LogFactory class.
 */
class LogFactoryTest {

    private LogFactory factory;

    @BeforeEach
    void setUp() {
        factory = new LogFactory();
    }

    @Test
    void testClassifyAPMLog() {
        String line = "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72";
        assertEquals(LogFactory.LogType.APM, factory.classifyLog(line));
    }

    @Test
    void testClassifyApplicationLog() {
        String line = "timestamp=2024-02-24T16:22:20Z level=INFO message=\"Test\" host=webserver1";
        assertEquals(LogFactory.LogType.APPLICATION, factory.classifyLog(line));
    }

    @Test
    void testClassifyRequestLog() {
        String line = "timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1";
        assertEquals(LogFactory.LogType.REQUEST, factory.classifyLog(line));
    }

    @Test
    void testClassifyUnknownLog() {
        String line = "some random text";
        assertEquals(LogFactory.LogType.UNKNOWN, factory.classifyLog(line));
    }

    @Test
    void testClassifyNullLog() {
        assertEquals(LogFactory.LogType.UNKNOWN, factory.classifyLog(null));
    }

    @Test
    void testClassifyEmptyLog() {
        assertEquals(LogFactory.LogType.UNKNOWN, factory.classifyLog(""));
        assertEquals(LogFactory.LogType.UNKNOWN, factory.classifyLog("   "));
    }

    @Test
    void testCreateAPMLog() {
        String line = "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72";
        Log log = factory.createLog(line);
        
        assertNotNull(log);
        assertInstanceOf(APMLog.class, log);
        assertEquals("APM", log.getType());
    }

    @Test
    void testCreateApplicationLog() {
        String line = "timestamp=2024-02-24T16:22:20Z level=INFO message=\"Test\" host=webserver1";
        Log log = factory.createLog(line);
        
        assertNotNull(log);
        assertInstanceOf(ApplicationLog.class, log);
        assertEquals("Application", log.getType());
    }

    @Test
    void testCreateRequestLog() {
        String line = "timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1";
        Log log = factory.createLog(line);
        
        assertNotNull(log);
        assertInstanceOf(RequestLog.class, log);
        assertEquals("Request", log.getType());
    }

    @Test
    void testCreateUnknownLogReturnsNull() {
        String line = "some random text";
        Log log = factory.createLog(line);
        
        assertNull(log);
    }
}

