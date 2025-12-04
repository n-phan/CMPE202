package com.logparser.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RequestLog class.
 */
class RequestLogTest {

    @Test
    void testParsePostRequest() {
        String line = "timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1";
        RequestLog log = new RequestLog(line);
        
        assertEquals("2024-02-24T16:22:25Z", log.getTimestamp());
        assertEquals("webserver1", log.getHost());
        assertEquals("POST", log.getRequestMethod());
        assertEquals("/api/update", log.getRequestUrl());
        assertEquals(202, log.getResponseStatus());
        assertEquals(200, log.getResponseTimeMs());
    }

    @Test
    void testParseGetRequest() {
        String line = "timestamp=2024-02-24T16:22:40Z request_method=GET request_url=\"/api/status\" response_status=200 response_time_ms=100 host=webserver1";
        RequestLog log = new RequestLog(line);
        
        assertEquals("GET", log.getRequestMethod());
        assertEquals("/api/status", log.getRequestUrl());
        assertEquals(200, log.getResponseStatus());
        assertEquals(100, log.getResponseTimeMs());
    }

    @Test
    void testParse404Response() {
        String line = "timestamp=2024-02-24T16:23:10Z request_method=GET request_url=\"/home\" response_status=404 response_time_ms=25 host=webserver1";
        RequestLog log = new RequestLog(line);
        
        assertEquals("/home", log.getRequestUrl());
        assertEquals(404, log.getResponseStatus());
    }

    @Test
    void testParse503Response() {
        String line = "timestamp=2024-02-24T16:22:55Z request_method=POST request_url=\"/api/retry\" response_status=503 response_time_ms=250 host=webserver1";
        RequestLog log = new RequestLog(line);
        
        assertEquals("/api/retry", log.getRequestUrl());
        assertEquals(503, log.getResponseStatus());
    }

    @Test
    void testGetType() {
        String line = "timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1";
        RequestLog log = new RequestLog(line);
        
        assertEquals("Request", log.getType());
    }

    @Test
    void testToMap() {
        String line = "timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1";
        RequestLog log = new RequestLog(line);
        
        var map = log.toMap();
        assertEquals("2024-02-24T16:22:25Z", map.get("timestamp"));
        assertEquals("webserver1", map.get("host"));
        assertEquals("POST", map.get("request_method"));
        assertEquals("/api/update", map.get("request_url"));
        assertEquals(202, map.get("response_status"));
        assertEquals(200, map.get("response_time_ms"));
    }
}

