package com.logparser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for LogParser class.
 */
class LogParserTest {

    @TempDir
    Path tempDir;
    
    private File inputFile;

    @BeforeEach
    void setUp() throws IOException {
        inputFile = tempDir.resolve("test_logs.txt").toFile();
    }

    private void writeTestFile(String content) throws IOException {
        try (FileWriter writer = new FileWriter(inputFile)) {
            writer.write(content);
        }
    }

    @Test
    void testParseAPMLogs() throws IOException {
        String content = """
            timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72
            timestamp=2024-02-24T16:22:30Z metric=cpu_usage_percent host=webserver1 value=65
            timestamp=2024-02-24T16:22:45Z metric=memory_usage_percent host=webserver1 value=85
            """;
        writeTestFile(content);
        
        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();
        
        assertEquals(3, parser.getApmLogCount());
        assertEquals(0, parser.getApplicationLogCount());
        assertEquals(0, parser.getRequestLogCount());
        
        Map<String, Object> apmAgg = parser.getApmAggregation();
        assertTrue(apmAgg.containsKey("cpu_usage_percent"));
        assertTrue(apmAgg.containsKey("memory_usage_percent"));
    }

    @Test
    void testParseApplicationLogs() throws IOException {
        String content = """
            timestamp=2024-02-24T16:22:20Z level=INFO message="Test message" host=webserver1
            timestamp=2024-02-24T16:22:35Z level=ERROR message="Error occurred" host=webserver1
            timestamp=2024-02-24T16:22:50Z level=WARNING message="Warning" host=webserver1
            """;
        writeTestFile(content);
        
        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();
        
        assertEquals(0, parser.getApmLogCount());
        assertEquals(3, parser.getApplicationLogCount());
        assertEquals(0, parser.getRequestLogCount());
        
        Map<String, Object> appAgg = parser.getApplicationAggregation();
        assertEquals(1, appAgg.get("INFO"));
        assertEquals(1, appAgg.get("ERROR"));
        assertEquals(1, appAgg.get("WARNING"));
    }

    @Test
    void testParseRequestLogs() throws IOException {
        String content = """
            timestamp=2024-02-24T16:22:25Z request_method=POST request_url="/api/update" response_status=202 response_time_ms=200 host=webserver1
            timestamp=2024-02-24T16:22:40Z request_method=GET request_url="/api/status" response_status=200 response_time_ms=100 host=webserver1
            """;
        writeTestFile(content);
        
        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();
        
        assertEquals(0, parser.getApmLogCount());
        assertEquals(0, parser.getApplicationLogCount());
        assertEquals(2, parser.getRequestLogCount());
        
        Map<String, Object> reqAgg = parser.getRequestAggregation();
        assertTrue(reqAgg.containsKey("/api/update"));
        assertTrue(reqAgg.containsKey("/api/status"));
    }

    @Test
    void testParseMixedLogs() throws IOException {
        String content = """
            timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72
            timestamp=2024-02-24T16:22:20Z level=INFO message="Scheduled maintenance starting" host=webserver1
            timestamp=2024-02-24T16:22:25Z request_method=POST request_url="/api/update" response_status=202 response_time_ms=200 host=webserver1
            timestamp=2024-02-24T16:22:30Z metric=memory_usage_percent host=webserver1 value=85
            timestamp=2024-02-24T16:22:35Z level=ERROR message="Update process failed" error_code=5012 host=webserver1
            timestamp=2024-02-24T16:22:40Z request_method=GET request_url="/api/status" response_status=200 response_time_ms=100 host=webserver1
            """;
        writeTestFile(content);
        
        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();
        
        assertEquals(2, parser.getApmLogCount());
        assertEquals(2, parser.getApplicationLogCount());
        assertEquals(2, parser.getRequestLogCount());
    }

    @Test
    void testParseEmptyFile() throws IOException {
        writeTestFile("");
        
        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();
        
        assertEquals(0, parser.getApmLogCount());
        assertEquals(0, parser.getApplicationLogCount());
        assertEquals(0, parser.getRequestLogCount());
    }

    @Test
    void testParseFileWithEmptyLines() throws IOException {
        String content = """
            timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72
            
            timestamp=2024-02-24T16:22:20Z level=INFO message="Test" host=webserver1
            
            """;
        writeTestFile(content);
        
        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();
        
        assertEquals(1, parser.getApmLogCount());
        assertEquals(1, parser.getApplicationLogCount());
    }

    @Test
    void testWriteOutput() throws IOException {
        String content = """
            timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72
            timestamp=2024-02-24T16:22:20Z level=INFO message="Test" host=webserver1
            timestamp=2024-02-24T16:22:25Z request_method=POST request_url="/api/update" response_status=202 response_time_ms=200 host=webserver1
            """;
        writeTestFile(content);
        
        // Change to temp directory for output
        String originalDir = System.getProperty("user.dir");
        try {
            System.setProperty("user.dir", tempDir.toString());
            
            LogParser parser = new LogParser(inputFile.getAbsolutePath());
            parser.parse();
            parser.writeOutput();
            
            // Check that output files were created
            assertTrue(new File("apm.json").exists() || new File(tempDir.resolve("apm.json").toString()).exists() 
                       || Files.exists(Path.of("apm.json")));
        } finally {
            System.setProperty("user.dir", originalDir);
        }
    }

    @Test
    void testAPMAggregationValues() throws IOException {
        String content = """
            timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=60
            timestamp=2024-02-24T16:22:30Z metric=cpu_usage_percent host=webserver1 value=70
            timestamp=2024-02-24T16:22:45Z metric=cpu_usage_percent host=webserver1 value=80
            timestamp=2024-02-24T16:23:00Z metric=cpu_usage_percent host=webserver1 value=90
            """;
        writeTestFile(content);
        
        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();
        
        Map<String, Object> apmAgg = parser.getApmAggregation();
        @SuppressWarnings("unchecked")
        Map<String, Object> cpuStats = (Map<String, Object>) apmAgg.get("cpu_usage_percent");
        
        assertEquals(60.0, cpuStats.get("minimum"));
        assertEquals(75.0, cpuStats.get("median"));
        assertEquals(75.0, cpuStats.get("average"));
        assertEquals(90.0, cpuStats.get("max"));
    }
}

