package com.logparser.aggregator;

import com.logparser.model.ApplicationLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ApplicationAggregator class.
 */
class ApplicationAggregatorTest {

    private ApplicationAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new ApplicationAggregator();
    }

    @Test
    void testSingleLogCount() {
        ApplicationLog log = new ApplicationLog("timestamp=2024-02-24T16:22:20Z level=INFO message=\"Test\" host=webserver1");
        aggregator.addLog(log);
        
        Map<String, Object> result = aggregator.aggregate();
        
        assertEquals(1, result.get("INFO"));
    }

    @Test
    void testMultipleLevels() {
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:20Z level=INFO message=\"Test\" host=webserver1"));
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:35Z level=ERROR message=\"Error\" host=webserver1"));
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:50Z level=DEBUG message=\"Debug\" host=webserver1"));
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:23:20Z level=WARNING message=\"Warning\" host=webserver1"));
        
        Map<String, Object> result = aggregator.aggregate();
        
        assertEquals(1, result.get("INFO"));
        assertEquals(1, result.get("ERROR"));
        assertEquals(1, result.get("DEBUG"));
        assertEquals(1, result.get("WARNING"));
    }

    @Test
    void testMultipleLogsOfSameLevel() {
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:20Z level=INFO message=\"Test1\" host=webserver1"));
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:35Z level=INFO message=\"Test2\" host=webserver1"));
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:50Z level=INFO message=\"Test3\" host=webserver1"));
        
        Map<String, Object> result = aggregator.aggregate();
        
        assertEquals(3, result.get("INFO"));
    }

    @Test
    void testMixedLevelCounts() {
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:20Z level=INFO message=\"Info1\" host=webserver1"));
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:35Z level=ERROR message=\"Error1\" host=webserver1"));
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:50Z level=INFO message=\"Info2\" host=webserver1"));
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:23:20Z level=ERROR message=\"Error2\" host=webserver1"));
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:23:35Z level=INFO message=\"Info3\" host=webserver1"));
        
        Map<String, Object> result = aggregator.aggregate();
        
        assertEquals(3, result.get("INFO"));
        assertEquals(2, result.get("ERROR"));
    }

    @Test
    void testAddNullLog() {
        aggregator.addLog(null);
        Map<String, Object> result = aggregator.aggregate();
        assertTrue(result.isEmpty());
    }

    @Test
    void testAddLogsAsList() {
        ApplicationLog log1 = new ApplicationLog("timestamp=2024-02-24T16:22:20Z level=INFO message=\"Test1\" host=webserver1");
        ApplicationLog log2 = new ApplicationLog("timestamp=2024-02-24T16:22:35Z level=ERROR message=\"Test2\" host=webserver1");
        
        aggregator.addLogs(Arrays.asList(log1, log2));
        
        Map<String, Object> result = aggregator.aggregate();
        assertEquals(1, result.get("INFO"));
        assertEquals(1, result.get("ERROR"));
    }

    @Test
    void testEmptyAggregation() {
        Map<String, Object> result = aggregator.aggregate();
        assertTrue(result.isEmpty());
    }

    @Test
    void testCaseNormalization() {
        // Level should be normalized to uppercase
        aggregator.addLog(new ApplicationLog("timestamp=2024-02-24T16:22:20Z level=info message=\"Test\" host=webserver1"));
        
        Map<String, Object> result = aggregator.aggregate();
        assertEquals(1, result.get("INFO"));
    }
}

