package com.logparser.aggregator;

import com.logparser.model.ApplicationLog;
import java.util.*;

/**
 * Aggregator for Application logs.
 * Counts logs by severity level (ERROR, WARNING, INFO, DEBUG).
 */
public class ApplicationAggregator implements LogAggregator<ApplicationLog> {
    
    // Map of level to count
    private final Map<String, Integer> levelCounts = new LinkedHashMap<>();

    @Override
    public void addLog(ApplicationLog log) {
        if (log == null || log.getLevel() == null) {
            return;
        }
        
        String level = log.getLevel().toUpperCase();
        levelCounts.merge(level, 1, Integer::sum);
    }

    @Override
    public void addLogs(List<ApplicationLog> logs) {
        if (logs != null) {
            logs.forEach(this::addLog);
        }
    }

    @Override
    public Map<String, Object> aggregate() {
        // Return a copy of the counts as the result
        return new LinkedHashMap<>(levelCounts);
    }
}

