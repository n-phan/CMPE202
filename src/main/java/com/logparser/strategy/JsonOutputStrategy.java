package com.logparser.strategy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

/**
 * Concrete Strategy for JSON output format.
 * Uses Gson for JSON serialization.
 */
public class JsonOutputStrategy implements OutputStrategy {
    
    private final Gson gson;

    public JsonOutputStrategy() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .create();
    }

    @Override
    public void write(Map<String, Object> data, String filename) throws IOException {
        String json = gson.toJson(data);
        
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(json);
        }
    }

    @Override
    public String getExtension() {
        return "json";
    }
}

