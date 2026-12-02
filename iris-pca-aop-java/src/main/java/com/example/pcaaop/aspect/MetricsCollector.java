package com.example.pcaaop.aspect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MetricsCollector {

    public static class MetricEntry {
        private final String methodName;
        private final double durationMs;
        private final long usedMemoryKb;
        private final String status;

        public MetricEntry(String methodName, double durationMs, long usedMemoryKb, String status) {
            this.methodName = methodName;
            this.durationMs = durationMs;
            this.usedMemoryKb = usedMemoryKb;
            this.status = status;
        }

        public String methodName() {
            return methodName;
        }

        public double durationMs() {
            return durationMs;
        }

        public long usedMemoryKb() {
            return usedMemoryKb;
        }

        public String status() {
            return status;
        }
    }

    private static final List<MetricEntry> ENTRIES = new ArrayList<>();

    public static void record(String methodName, double durationMs, long usedMemoryKb, String status) {
        ENTRIES.add(new MetricEntry(methodName, durationMs, usedMemoryKb, status));
    }

    public static List<MetricEntry> getEntries() {
        return Collections.unmodifiableList(ENTRIES);
    }
}