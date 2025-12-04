package com.logparser.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for APMLog class.
 */
class APMLogTest {

    @Test
    void testParseCpuUsageLog() {
        String line = "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72";
        APMLog log = new APMLog(line);
        
        assertEquals("2024-02-24T16:22:15Z", log.getTimestamp());
        assertEquals("webserver1", log.getHost());
        assertEquals("cpu_usage_percent", log.getMetric());
        assertEquals(72.0, log.getValue(), 0.001);
        assertNull(log.getMountpoint());
        assertNull(log.getNetworkInterface());
    }

    @Test
    void testParseMemoryUsageLog() {
        String line = "timestamp=2024-02-24T16:22:30Z metric=memory_usage_percent host=webserver1 value=85";
        APMLog log = new APMLog(line);
        
        assertEquals("memory_usage_percent", log.getMetric());
        assertEquals(85.0, log.getValue(), 0.001);
    }

    @Test
    void testParseDiskUsageLog() {
        String line = "timestamp=2024-02-24T16:22:45Z metric=disk_usage_percent mountpoint=/ host=webserver1 value=68";
        APMLog log = new APMLog(line);
        
        assertEquals("disk_usage_percent", log.getMetric());
        assertEquals(68.0, log.getValue(), 0.001);
        assertEquals("/", log.getMountpoint());
    }

    @Test
    void testParseNetworkLog() {
        String line = "timestamp=2024-02-24T16:23:00Z metric=network_bytes_in host=webserver1 interface=eth0 value=543210";
        APMLog log = new APMLog(line);
        
        assertEquals("network_bytes_in", log.getMetric());
        assertEquals(543210.0, log.getValue(), 0.001);
        assertEquals("eth0", log.getNetworkInterface());
    }

    @Test
    void testGetType() {
        String line = "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72";
        APMLog log = new APMLog(line);
        
        assertEquals("APM", log.getType());
    }

    @Test
    void testToMap() {
        String line = "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72";
        APMLog log = new APMLog(line);
        
        var map = log.toMap();
        assertEquals("2024-02-24T16:22:15Z", map.get("timestamp"));
        assertEquals("webserver1", map.get("host"));
        assertEquals("cpu_usage_percent", map.get("metric"));
        assertEquals(72.0, map.get("value"));
    }
}

