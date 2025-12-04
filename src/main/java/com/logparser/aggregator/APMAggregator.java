package com.logparser.aggregator;

import com.logparser.model.APMLog;
import java.util.*;

/**
 * Aggregator for APM logs.
 * Calculates min, median, average, and max for each metric type.
 */
public class APMAggregator implements LogAggregator<APMLog> {
    
    // Map of metric name to list of values
    private final Map<String, List<Double>> metricValues = new LinkedHashMap<>();

    @Override
    public void addLog(APMLog log) {
        if (log == null || log.getMetric() == null) {
            return;
        }
        
        metricValues.computeIfAbsent(log.getMetric(), k -> new ArrayList<>())
                    .add(log.getValue());
    }

    @Override
    public void addLogs(List<APMLog> logs) {
        if (logs != null) {
            logs.forEach(this::addLog);
        }
    }

    @Override
    public Map<String, Object> aggregate() {
        Map<String, Object> result = new LinkedHashMap<>();
        
        for (Map.Entry<String, List<Double>> entry : metricValues.entrySet()) {
            String metric = entry.getKey();
            List<Double> values = entry.getValue();
            
            if (!values.isEmpty()) {
                Map<String, Object> stats = new LinkedHashMap<>();
                stats.put("minimum", calculateMin(values));
                stats.put("median", calculateMedian(values));
                stats.put("average", calculateAverage(values));
                stats.put("max", calculateMax(values));
                result.put(metric, stats);
            }
        }
        
        return result;
    }

    private double calculateMin(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).min().orElse(0);
    }

    private double calculateMax(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).max().orElse(0);
    }

    private double calculateAverage(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    private double calculateMedian(List<Double> values) {
        if (values.isEmpty()) {
            return 0;
        }
        
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        
        int size = sorted.size();
        if (size % 2 == 0) {
            return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
        } else {
            return sorted.get(size / 2);
        }
    }
}

