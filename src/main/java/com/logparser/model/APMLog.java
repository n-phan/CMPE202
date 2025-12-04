package com.logparser.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Concrete Product for APM (Application Performance Metrics) logs.
 * Contains metrics like CPU usage, memory usage, disk usage, network I/O.
 */
public class APMLog extends Log {
    private String metric;
    private double value;
    private String mountpoint;
    private String networkInterface;

    public APMLog(String rawLine) {
        super(rawLine);
        parse();
    }

    @Override
    public void parse() {
        this.timestamp = extractValue("timestamp");
        this.host = extractValue("host");
        this.metric = extractValue("metric");
        
        String valueStr = extractValue("value");
        if (valueStr != null) {
            this.value = Double.parseDouble(valueStr);
        }
        
        this.mountpoint = extractValue("mountpoint");
        this.networkInterface = extractValue("interface");
    }

    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("timestamp", timestamp);
        map.put("host", host);
        map.put("metric", metric);
        map.put("value", value);
        if (mountpoint != null) {
            map.put("mountpoint", mountpoint);
        }
        if (networkInterface != null) {
            map.put("interface", networkInterface);
        }
        return map;
    }

    @Override
    public String getType() {
        return "APM";
    }

    // Getters
    public String getMetric() {
        return metric;
    }

    public double getValue() {
        return value;
    }

    public String getMountpoint() {
        return mountpoint;
    }

    public String getNetworkInterface() {
        return networkInterface;
    }
}

