package com.logparser.aggregator;

import com.logparser.model.RequestLog;
import java.util.*;

/**
 * Aggregator for Request logs.
 * Per API route, calculates:
 * - Response times: min, 50th, 90th, 95th, 99th percentile, max
 * - Status codes: count by category (2XX, 4XX, 5XX)
 */
public class RequestAggregator implements LogAggregator<RequestLog> {
    
    // Map of route to request data
    private final Map<String, RouteData> routeDataMap = new LinkedHashMap<>();

    /**
     * Inner class to hold data for a single route.
     */
    private static class RouteData {
        List<Integer> responseTimes = new ArrayList<>();
        int count2XX = 0;
        int count4XX = 0;
        int count5XX = 0;
    }

    @Override
    public void addLog(RequestLog log) {
        if (log == null || log.getRequestUrl() == null) {
            return;
        }
        
        String route = log.getRequestUrl();
        RouteData data = routeDataMap.computeIfAbsent(route, k -> new RouteData());
        
        data.responseTimes.add(log.getResponseTimeMs());
        
        int status = log.getResponseStatus();
        if (status >= 200 && status < 300) {
            data.count2XX++;
        } else if (status >= 400 && status < 500) {
            data.count4XX++;
        } else if (status >= 500 && status < 600) {
            data.count5XX++;
        }
    }

    @Override
    public void addLogs(List<RequestLog> logs) {
        if (logs != null) {
            logs.forEach(this::addLog);
        }
    }

    @Override
    public Map<String, Object> aggregate() {
        Map<String, Object> result = new LinkedHashMap<>();
        
        for (Map.Entry<String, RouteData> entry : routeDataMap.entrySet()) {
            String route = entry.getKey();
            RouteData data = entry.getValue();
            
            Map<String, Object> routeStats = new LinkedHashMap<>();
            
            // Response times statistics
            Map<String, Object> responseTimesStats = new LinkedHashMap<>();
            List<Integer> times = data.responseTimes;
            
            if (!times.isEmpty()) {
                Collections.sort(times);
                responseTimesStats.put("min", times.get(0));
                responseTimesStats.put("50_percentile", calculatePercentile(times, 50));
                responseTimesStats.put("90_percentile", calculatePercentile(times, 90));
                responseTimesStats.put("95_percentile", calculatePercentile(times, 95));
                responseTimesStats.put("99_percentile", calculatePercentile(times, 99));
                responseTimesStats.put("max", times.get(times.size() - 1));
            }
            routeStats.put("response_times", responseTimesStats);
            
            // Status code counts
            Map<String, Object> statusCodes = new LinkedHashMap<>();
            statusCodes.put("2XX", data.count2XX);
            statusCodes.put("4XX", data.count4XX);
            statusCodes.put("5XX", data.count5XX);
            routeStats.put("status_codes", statusCodes);
            
            result.put(route, routeStats);
        }
        
        return result;
    }

    /**
     * Calculate the percentile value from a sorted list.
     * Uses nearest-rank method.
     */
    private int calculatePercentile(List<Integer> sortedValues, int percentile) {
        if (sortedValues.isEmpty()) {
            return 0;
        }
        
        if (percentile <= 0) {
            return sortedValues.get(0);
        }
        if (percentile >= 100) {
            return sortedValues.get(sortedValues.size() - 1);
        }
        
        // Nearest-rank method
        double rank = (percentile / 100.0) * sortedValues.size();
        int index = (int) Math.ceil(rank) - 1;
        index = Math.max(0, Math.min(index, sortedValues.size() - 1));
        
        return sortedValues.get(index);
    }
}

