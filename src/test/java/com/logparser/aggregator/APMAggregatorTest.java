package com.logparser.aggregator;

import com.logparser.model.APMLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for APMAggregator class.
 */
class APMAggregatorTest {

    private APMAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new APMAggregator();
    }

    @Test
    void testSingleMetricAggregation() {
        APMLog log = new APMLog("timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72");
        aggregator.addLog(log);
        
        Map<String, Object> result = aggregator.aggregate();
        
        assertTrue(result.containsKey("cpu_usage_percent"));
        @SuppressWarnings("unchecked")
        Map<String, Object> stats = (Map<String, Object>) result.get("cpu_usage_percent");
        assertEquals(72.0, stats.get("minimum"));
        assertEquals(72.0, stats.get("median"));
        assertEquals(72.0, stats.get("average"));
        assertEquals(72.0, stats.get("max"));
    }

    @Test
    void testMultipleValuesForSameMetric() {
        // Add multiple CPU usage values
        aggregator.addLog(new APMLog("timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=60"));
        aggregator.addLog(new APMLog("timestamp=2024-02-24T16:22:30Z metric=cpu_usage_percent host=webserver1 value=70"));
        aggregator.addLog(new APMLog("timestamp=2024-02-24T16:22:45Z metric=cpu_usage_percent host=webserver1 value=80"));
        aggregator.addLog(new APMLog("timestamp=2024-02-24T16:23:00Z metric=cpu_usage_percent host=webserver1 value=90"));
        
        Map<String, Object> result = aggregator.aggregate();
        
        @SuppressWarnings("unchecked")
        Map<String, Object> stats = (Map<String, Object>) result.get("cpu_usage_percent");
        assertEquals(60.0, stats.get("minimum"));
        assertEquals(75.0, stats.get("median")); // (70 + 80) / 2
        assertEquals(75.0, stats.get("average")); // (60 + 70 + 80 + 90) / 4
        assertEquals(90.0, stats.get("max"));
    }

    @Test
    void testMultipleMetrics() {
        aggregator.addLog(new APMLog("timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72"));
        aggregator.addLog(new APMLog("timestamp=2024-02-24T16:22:30Z metric=memory_usage_percent host=webserver1 value=85"));
        
        Map<String, Object> result = aggregator.aggregate();
        
        assertTrue(result.containsKey("cpu_usage_percent"));
        assertTrue(result.containsKey("memory_usage_percent"));
        assertEquals(2, result.size());
    }

    @Test
    void testMedianWithOddNumberOfValues() {
        aggregator.addLog(new APMLog("timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=10"));
        aggregator.addLog(new APMLog("timestamp=2024-02-24T16:22:30Z metric=cpu_usage_percent host=webserver1 value=20"));
        aggregator.addLog(new APMLog("timestamp=2024-02-24T16:22:45Z metric=cpu_usage_percent host=webserver1 value=30"));
        
        Map<String, Object> result = aggregator.aggregate();
        
        @SuppressWarnings("unchecked")
        Map<String, Object> stats = (Map<String, Object>) result.get("cpu_usage_percent");
        assertEquals(20.0, stats.get("median")); // Middle value
    }

    @Test
    void testAddNullLog() {
        aggregator.addLog(null);
        Map<String, Object> result = aggregator.aggregate();
        assertTrue(result.isEmpty());
    }

    @Test
    void testAddLogsAsList() {
        APMLog log1 = new APMLog("timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72");
        APMLog log2 = new APMLog("timestamp=2024-02-24T16:22:30Z metric=cpu_usage_percent host=webserver1 value=65");
        
        aggregator.addLogs(Arrays.asList(log1, log2));
        
        Map<String, Object> result = aggregator.aggregate();
        assertTrue(result.containsKey("cpu_usage_percent"));
    }

    @Test
    void testEmptyAggregation() {
        Map<String, Object> result = aggregator.aggregate();
        assertTrue(result.isEmpty());
    }
}

