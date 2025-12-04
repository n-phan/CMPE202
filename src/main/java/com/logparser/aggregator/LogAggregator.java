package com.logparser.aggregator;

import com.logparser.model.Log;
import java.util.List;
import java.util.Map;

/**
 * Interface for log aggregators.
 * Different log types have different aggregation strategies.
 */
public interface LogAggregator<T extends Log> {
    
    /**
     * Add a log entry to the aggregator.
     * 
     * @param log The log entry to add
     */
    void addLog(T log);
    
    /**
     * Add multiple log entries to the aggregator.
     * 
     * @param logs List of log entries to add
     */
    void addLogs(List<T> logs);
    
    /**
     * Compute and return the aggregation results.
     * 
     * @return Map containing the aggregated data
     */
    Map<String, Object> aggregate();
}

