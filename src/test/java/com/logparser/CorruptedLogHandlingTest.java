package com.logparser;

import com.logparser.factory.LogFactory;
import com.logparser.model.Log;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests to verify that corrupted or incompatible log lines are properly ignored.
 */
class CorruptedLogHandlingTest {

    @TempDir
    Path tempDir;

    private LogFactory factory;

    @BeforeEach
    void setUp() {
        factory = new LogFactory();
    }

    // ===========================================
    // LogFactory Tests for Corrupted Lines
    // ===========================================

    @Test
    void testCorruptedLineReturnsNull() {
        String corruptedLine = "this is completely corrupted garbage data!!!";
        Log log = factory.createLog(corruptedLine);
        assertNull(log, "Corrupted line should return null");
    }

    @Test
    void testPartiallyCorruptedLineReturnsNull() {
        // Missing the key identifier fields
        String partialLine = "timestamp=2024-02-24T16:22:15Z host=webserver1 some_field=value";
        Log log = factory.createLog(partialLine);
        assertNull(log, "Partially corrupted line without type identifier should return null");
    }

    @Test
    void testRandomTextReturnsNull() {
        String randomText = "Lorem ipsum dolor sit amet";
        Log log = factory.createLog(randomText);
        assertNull(log, "Random text should return null");
    }

    @Test
    void testSpecialCharactersOnlyReturnsNull() {
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
        Log log = factory.createLog(specialChars);
        assertNull(log, "Special characters only should return null");
    }

    @Test
    void testNumbersOnlyReturnsNull() {
        String numbersOnly = "1234567890";
        Log log = factory.createLog(numbersOnly);
        assertNull(log, "Numbers only should return null");
    }

    @Test
    void testEmptyStringReturnsNull() {
        Log log = factory.createLog("");
        assertNull(log, "Empty string should return null");
    }

    @Test
    void testWhitespaceOnlyReturnsNull() {
        Log log = factory.createLog("     ");
        assertNull(log, "Whitespace only should return null");
    }

    @Test
    void testNullInputReturnsNull() {
        Log log = factory.createLog(null);
        assertNull(log, "Null input should return null");
    }

    @Test
    void testJsonFormatReturnsNull() {
        // JSON format is not our expected log format
        String jsonLine = "{\"timestamp\": \"2024-02-24T16:22:15Z\", \"metric\": \"cpu_usage\"}";
        Log log = factory.createLog(jsonLine);
        // This might actually match because it contains "metric" - let's check
        // If it contains "metric=" it would match, but JSON uses "metric":
        assertNull(log, "JSON format without key=value pairs should return null");
    }

    @Test
    void testXmlFormatReturnsNull() {
        String xmlLine = "<log><timestamp>2024-02-24T16:22:15Z</timestamp><metric>cpu_usage</metric></log>";
        Log log = factory.createLog(xmlLine);
        assertNull(log, "XML format should return null");
    }

    // ===========================================
    // LogParser Integration Tests with Corrupted Files
    // ===========================================

    @Test
    void testParserIgnoresCorruptedLines() throws IOException {
        String content = """
            timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72
            this is a corrupted line that should be ignored
            timestamp=2024-02-24T16:22:20Z level=INFO message="Valid log" host=webserver1
            another corrupted line @#$%^&*
            timestamp=2024-02-24T16:22:25Z request_method=POST request_url="/api/test" response_status=200 response_time_ms=100 host=webserver1
            random garbage text here
            """;

        File inputFile = tempDir.resolve("corrupted_logs.txt").toFile();
        try (FileWriter writer = new FileWriter(inputFile)) {
            writer.write(content);
        }

        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();

        // Should only count valid logs, ignoring corrupted ones
        assertEquals(1, parser.getApmLogCount(), "Should have 1 valid APM log");
        assertEquals(1, parser.getApplicationLogCount(), "Should have 1 valid Application log");
        assertEquals(1, parser.getRequestLogCount(), "Should have 1 valid Request log");
    }

    @Test
    void testParserWithAllCorruptedLines() throws IOException {
        String content = """
            corrupted line 1
            corrupted line 2
            random garbage
            !@#$%^&*()
            12345
            """;

        File inputFile = tempDir.resolve("all_corrupted.txt").toFile();
        try (FileWriter writer = new FileWriter(inputFile)) {
            writer.write(content);
        }

        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();

        // All lines are corrupted, so no logs should be parsed
        assertEquals(0, parser.getApmLogCount());
        assertEquals(0, parser.getApplicationLogCount());
        assertEquals(0, parser.getRequestLogCount());

        // Aggregations should be empty but not null
        assertTrue(parser.getApmAggregation().isEmpty());
        assertTrue(parser.getApplicationAggregation().isEmpty());
        assertTrue(parser.getRequestAggregation().isEmpty());
    }

    @Test
    void testParserWithMixedValidAndCorruptedLines() throws IOException {
        String content = """
            garbage at the start
            timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=60
            more garbage in the middle
            timestamp=2024-02-24T16:22:30Z metric=cpu_usage_percent host=webserver1 value=80
            timestamp=2024-02-24T16:22:35Z level=ERROR message="Test error" host=webserver1
            !@#$%^&*()
            12345 random numbers
            timestamp=2024-02-24T16:22:40Z request_method=GET request_url="/api/test" response_status=200 response_time_ms=50 host=webserver1
            final garbage line
            """;

        File inputFile = tempDir.resolve("mixed_logs.txt").toFile();
        try (FileWriter writer = new FileWriter(inputFile)) {
            writer.write(content);
        }

        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();

        assertEquals(2, parser.getApmLogCount());
        assertEquals(1, parser.getApplicationLogCount());
        assertEquals(1, parser.getRequestLogCount());

        // Verify APM aggregation works correctly despite corrupted lines
        Map<String, Object> apmAgg = parser.getApmAggregation();
        @SuppressWarnings("unchecked")
        Map<String, Object> cpuStats = (Map<String, Object>) apmAgg.get("cpu_usage_percent");
        assertEquals(60.0, cpuStats.get("minimum"));
        assertEquals(80.0, cpuStats.get("max"));
        assertEquals(70.0, cpuStats.get("average"));
    }

    @Test
    void testParserWithEmptyLinesAndCorruptedLines() throws IOException {
        String content = """
            
            timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72
            
            corrupted line
            
            timestamp=2024-02-24T16:22:20Z level=INFO message="Test" host=webserver1
            
            """;

        File inputFile = tempDir.resolve("empty_and_corrupted.txt").toFile();
        try (FileWriter writer = new FileWriter(inputFile)) {
            writer.write(content);
        }

        LogParser parser = new LogParser(inputFile.getAbsolutePath());
        parser.parse();

        assertEquals(1, parser.getApmLogCount());
        assertEquals(1, parser.getApplicationLogCount());
        assertEquals(0, parser.getRequestLogCount());
    }

    @Test
    void testClassifyCorruptedLogType() {
        // Verify that corrupted lines are classified as UNKNOWN
        assertEquals(LogFactory.LogType.UNKNOWN, factory.classifyLog("corrupted"));
        assertEquals(LogFactory.LogType.UNKNOWN, factory.classifyLog(""));
        assertEquals(LogFactory.LogType.UNKNOWN, factory.classifyLog(null));
        assertEquals(LogFactory.LogType.UNKNOWN, factory.classifyLog("   "));
        assertEquals(LogFactory.LogType.UNKNOWN, factory.classifyLog("timestamp=2024-02-24 host=server"));
    }

    @Test
    void testValidLogTypesAreStillClassifiedCorrectly() {
        // Ensure valid logs still work
        String apmLine = "timestamp=2024-02-24T16:22:15Z metric=cpu host=server value=50";
        String appLine = "timestamp=2024-02-24T16:22:15Z level=INFO message=\"test\" host=server";
        String reqLine = "timestamp=2024-02-24T16:22:15Z request_method=GET request_url=\"/\" response_status=200 response_time_ms=10 host=server";

        assertEquals(LogFactory.LogType.APM, factory.classifyLog(apmLine));
        assertEquals(LogFactory.LogType.APPLICATION, factory.classifyLog(appLine));
        assertEquals(LogFactory.LogType.REQUEST, factory.classifyLog(reqLine));
    }
}

