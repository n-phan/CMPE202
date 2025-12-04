package com.logparser.strategy;

import java.io.IOException;
import java.util.Map;

/**
 * Strategy interface for output formatting.
 * Part of the Strategy pattern - allows different output formats.
 */
public interface OutputStrategy {
    
    /**
     * Write the aggregated data to a file.
     * 
     * @param data The aggregated data to write
     * @param filename The output filename
     * @throws IOException If writing fails
     */
    void write(Map<String, Object> data, String filename) throws IOException;
    
    /**
     * Get the file extension for this output format.
     * 
     * @return The file extension (e.g., "json", "xml")
     */
    String getExtension();
}

