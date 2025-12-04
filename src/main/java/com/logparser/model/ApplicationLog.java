package com.logparser.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Concrete Product for Application logs.
 * Contains application events like errors, warnings, and info messages.
 */
public class ApplicationLog extends Log {
    private String level;
    private String message;
    private String errorCode;
    private String userId;
    private String attempt;

    public ApplicationLog(String rawLine) {
        super(rawLine);
        parse();
    }

    @Override
    public void parse() {
        this.timestamp = extractValue("timestamp");
        this.host = extractValue("host");
        this.level = extractValue("level");
        this.message = extractValue("message");
        this.errorCode = extractValue("error_code");
        this.userId = extractValue("user_id");
        this.attempt = extractValue("attempt");
    }

    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("timestamp", timestamp);
        map.put("host", host);
        map.put("level", level);
        map.put("message", message);
        if (errorCode != null) {
            map.put("error_code", errorCode);
        }
        if (userId != null) {
            map.put("user_id", userId);
        }
        if (attempt != null) {
            map.put("attempt", attempt);
        }
        return map;
    }

    @Override
    public String getType() {
        return "Application";
    }

    // Getters
    public String getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getUserId() {
        return userId;
    }

    public String getAttempt() {
        return attempt;
    }
}

