package com.logparser.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Concrete Product for Request logs.
 * Contains HTTP request details like method, URL, status, and response time.
 */
public class RequestLog extends Log {
    private String requestMethod;
    private String requestUrl;
    private int responseStatus;
    private int responseTimeMs;

    public RequestLog(String rawLine) {
        super(rawLine);
        parse();
    }

    @Override
    public void parse() {
        this.timestamp = extractValue("timestamp");
        this.host = extractValue("host");
        this.requestMethod = extractValue("request_method");
        this.requestUrl = extractValue("request_url");
        
        String statusStr = extractValue("response_status");
        if (statusStr != null) {
            this.responseStatus = Integer.parseInt(statusStr);
        }
        
        String timeStr = extractValue("response_time_ms");
        if (timeStr != null) {
            this.responseTimeMs = Integer.parseInt(timeStr);
        }
    }

    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("timestamp", timestamp);
        map.put("host", host);
        map.put("request_method", requestMethod);
        map.put("request_url", requestUrl);
        map.put("response_status", responseStatus);
        map.put("response_time_ms", responseTimeMs);
        return map;
    }

    @Override
    public String getType() {
        return "Request";
    }

    // Getters
    public String getRequestMethod() {
        return requestMethod;
    }

    public String getRequestUrl() {
        return requestUrl;
    }

    public int getResponseStatus() {
        return responseStatus;
    }

    public int getResponseTimeMs() {
        return responseTimeMs;
    }
}

