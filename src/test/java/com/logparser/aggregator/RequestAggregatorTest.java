package com.logparser.aggregator;

import com.logparser.model.RequestLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RequestAggregator class.
 */
class RequestAggregatorTest {

    private RequestAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new RequestAggregator();
    }

    @Test
    void testSingleRequestAggregation() {
        RequestLog log = new RequestLog("timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1");
        aggregator.addLog(log);
        
        Map<String, Object> result = aggregator.aggregate();
        
        assertTrue(result.containsKey("/api/update"));
        @SuppressWarnings("unchecked")
        Map<String, Object> routeStats = (Map<String, Object>) result.get("/api/update");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> responseTimes = (Map<String, Object>) routeStats.get("response_times");
        assertEquals(200, responseTimes.get("min"));
        assertEquals(200, responseTimes.get("max"));
        assertEquals(200, responseTimes.get("50_percentile"));
        
        @SuppressWarnings("unchecked")
        Map<String, Object> statusCodes = (Map<String, Object>) routeStats.get("status_codes");
        assertEquals(1, statusCodes.get("2XX"));
        assertEquals(0, statusCodes.get("4XX"));
        assertEquals(0, statusCodes.get("5XX"));
    }

    @Test
    void testMultipleRequestsSameRoute() {
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:22:25Z request_method=GET request_url=\"/api/status\" response_status=200 response_time_ms=100 host=webserver1"));
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:22:40Z request_method=GET request_url=\"/api/status\" response_status=200 response_time_ms=150 host=webserver1"));
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:22:55Z request_method=GET request_url=\"/api/status\" response_status=200 response_time_ms=180 host=webserver1"));
        
        Map<String, Object> result = aggregator.aggregate();
        
        @SuppressWarnings("unchecked")
        Map<String, Object> routeStats = (Map<String, Object>) result.get("/api/status");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> responseTimes = (Map<String, Object>) routeStats.get("response_times");
        assertEquals(100, responseTimes.get("min"));
        assertEquals(180, responseTimes.get("max"));
        
        @SuppressWarnings("unchecked")
        Map<String, Object> statusCodes = (Map<String, Object>) routeStats.get("status_codes");
        assertEquals(3, statusCodes.get("2XX"));
    }

    @Test
    void testMultipleRoutes() {
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1"));
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:22:40Z request_method=GET request_url=\"/api/status\" response_status=200 response_time_ms=100 host=webserver1"));
        
        Map<String, Object> result = aggregator.aggregate();
        
        assertTrue(result.containsKey("/api/update"));
        assertTrue(result.containsKey("/api/status"));
        assertEquals(2, result.size());
    }

    @Test
    void testStatusCodeCategories() {
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:22:25Z request_method=GET request_url=\"/api/test\" response_status=200 response_time_ms=100 host=webserver1"));
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:22:40Z request_method=GET request_url=\"/api/test\" response_status=201 response_time_ms=100 host=webserver1"));
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:22:55Z request_method=GET request_url=\"/api/test\" response_status=404 response_time_ms=100 host=webserver1"));
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:23:10Z request_method=GET request_url=\"/api/test\" response_status=500 response_time_ms=100 host=webserver1"));
        aggregator.addLog(new RequestLog("timestamp=2024-02-24T16:23:25Z request_method=GET request_url=\"/api/test\" response_status=503 response_time_ms=100 host=webserver1"));
        
        Map<String, Object> result = aggregator.aggregate();
        
        @SuppressWarnings("unchecked")
        Map<String, Object> routeStats = (Map<String, Object>) result.get("/api/test");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> statusCodes = (Map<String, Object>) routeStats.get("status_codes");
        assertEquals(2, statusCodes.get("2XX")); // 200, 201
        assertEquals(1, statusCodes.get("4XX")); // 404
        assertEquals(2, statusCodes.get("5XX")); // 500, 503
    }

    @Test
    void testPercentileCalculation() {
        // Add 100 requests with response times 1-100
        for (int i = 1; i <= 100; i++) {
            aggregator.addLog(new RequestLog(String.format(
                "timestamp=2024-02-24T16:22:25Z request_method=GET request_url=\"/api/test\" response_status=200 response_time_ms=%d host=webserver1", i)));
        }
        
        Map<String, Object> result = aggregator.aggregate();
        
        @SuppressWarnings("unchecked")
        Map<String, Object> routeStats = (Map<String, Object>) result.get("/api/test");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> responseTimes = (Map<String, Object>) routeStats.get("response_times");
        
        assertEquals(1, responseTimes.get("min"));
        assertEquals(100, responseTimes.get("max"));
        assertEquals(50, responseTimes.get("50_percentile"));
        assertEquals(90, responseTimes.get("90_percentile"));
        assertEquals(95, responseTimes.get("95_percentile"));
        assertEquals(99, responseTimes.get("99_percentile"));
    }

    @Test
    void testAddNullLog() {
        aggregator.addLog(null);
        Map<String, Object> result = aggregator.aggregate();
        assertTrue(result.isEmpty());
    }

    @Test
    void testAddLogsAsList() {
        RequestLog log1 = new RequestLog("timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1");
        RequestLog log2 = new RequestLog("timestamp=2024-02-24T16:22:40Z request_method=GET request_url=\"/api/status\" response_status=200 response_time_ms=100 host=webserver1");
        
        aggregator.addLogs(Arrays.asList(log1, log2));
        
        Map<String, Object> result = aggregator.aggregate();
        assertEquals(2, result.size());
    }

    @Test
    void testEmptyAggregation() {
        Map<String, Object> result = aggregator.aggregate();
        assertTrue(result.isEmpty());
    }
}

