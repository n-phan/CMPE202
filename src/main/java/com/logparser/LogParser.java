package com.logparser;

import com.logparser.aggregator.APMAggregator;
import com.logparser.aggregator.ApplicationAggregator;
import com.logparser.aggregator.RequestAggregator;
import com.logparser.factory.LogFactory;
import com.logparser.model.APMLog;
import com.logparser.model.ApplicationLog;
import com.logparser.model.Log;
import com.logparser.model.RequestLog;
import com.logparser.strategy.JsonOutputStrategy;
import com.logparser.strategy.OutputStrategy;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Main LogParser class that orchestrates the parsing, classification,
 * aggregation, and output of log files.
 */
public class LogParser {
    
    private final String inputFile;
    private final OutputStrategy outputStrategy;
    private final LogFactory logFactory;
    
    // Aggregators for each log type
    private final APMAggregator apmAggregator;
    private final ApplicationAggregator applicationAggregator;
    private final RequestAggregator requestAggregator;
    
    // Parsed logs
    private final List<APMLog> apmLogs;
    private final List<ApplicationLog> applicationLogs;
    private final List<RequestLog> requestLogs;
    
    // Count of invalid/corrupted log entries
    private int invalidLogCount;

    /**
     * Create a LogParser with the specified input file and output strategy.
     * 
     * @param inputFile The input log file path
     * @param outputStrategy The strategy for output formatting
     */
    public LogParser(String inputFile, OutputStrategy outputStrategy) {
        this.inputFile = inputFile;
        this.outputStrategy = outputStrategy;
        this.logFactory = new LogFactory();
        
        this.apmAggregator = new APMAggregator();
        this.applicationAggregator = new ApplicationAggregator();
        this.requestAggregator = new RequestAggregator();
        
        this.apmLogs = new ArrayList<>();
        this.applicationLogs = new ArrayList<>();
        this.requestLogs = new ArrayList<>();
        this.invalidLogCount = 0;
    }

    /**
     * Create a LogParser with default JSON output strategy.
     * 
     * @param inputFile The input log file path
     */
    public LogParser(String inputFile) {
        this(inputFile, new JsonOutputStrategy());
    }

    /**
     * Parse the input file and classify logs.
     * 
     * @throws IOException If reading the file fails
     */
    public void parse() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                Log log = logFactory.createLog(line);
                
                if (log instanceof APMLog apmLog) {
                    apmLogs.add(apmLog);
                    apmAggregator.addLog(apmLog);
                } else if (log instanceof ApplicationLog appLog) {
                    applicationLogs.add(appLog);
                    applicationAggregator.addLog(appLog);
                } else if (log instanceof RequestLog reqLog) {
                    requestLogs.add(reqLog);
                    requestAggregator.addLog(reqLog);
                } else {
                    // Log was not recognized (corrupted or incompatible)
                    invalidLogCount++;
                }
            }
        }
    }

    /**
     * Write aggregated results to output files.
     * Creates apm.json, application.json, and request.json
     * 
     * @throws IOException If writing fails
     */
    public void writeOutput() throws IOException {
        // Write APM aggregation
        Map<String, Object> apmData = apmAggregator.aggregate();
        outputStrategy.write(apmData, "apm.json");
        
        // Write Application aggregation
        Map<String, Object> appData = applicationAggregator.aggregate();
        outputStrategy.write(appData, "application.json");
        
        // Write Request aggregation
        Map<String, Object> reqData = requestAggregator.aggregate();
        outputStrategy.write(reqData, "request.json");
    }

    /**
     * Get the aggregation results for APM logs.
     */
    public Map<String, Object> getApmAggregation() {
        return apmAggregator.aggregate();
    }

    /**
     * Get the aggregation results for Application logs.
     */
    public Map<String, Object> getApplicationAggregation() {
        return applicationAggregator.aggregate();
    }

    /**
     * Get the aggregation results for Request logs.
     */
    public Map<String, Object> getRequestAggregation() {
        return requestAggregator.aggregate();
    }

    /**
     * Get the number of APM logs parsed.
     */
    public int getApmLogCount() {
        return apmLogs.size();
    }

    /**
     * Get the number of Application logs parsed.
     */
    public int getApplicationLogCount() {
        return applicationLogs.size();
    }

    /**
     * Get the number of Request logs parsed.
     */
    public int getRequestLogCount() {
        return requestLogs.size();
    }

    /**
     * Get the number of invalid/corrupted log entries that were skipped.
     */
    public int getInvalidLogCount() {
        return invalidLogCount;
    }
}

