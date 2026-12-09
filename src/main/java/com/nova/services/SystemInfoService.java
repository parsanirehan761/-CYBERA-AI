package com.nova.services;

import com.nova.utilities.DateTimeUtil;

import java.lang.management.ManagementFactory;

/**
 * Collects live OS, JVM, memory, CPU, and application uptime metrics.
 */
public class SystemInfoService {

    public record SystemSnapshot(
            String osName,
            String osVersion,
            String osArch,
            String javaVersion,
            long usedMemoryMb,
            long availableMemoryMb,
            long maxMemoryMb,
            int processors,
            String uptimeFormatted
    ) {
    }

    public SystemSnapshot getSnapshot() {
        Runtime runtime = Runtime.getRuntime();
        long maxBytes = runtime.maxMemory();
        long totalBytes = runtime.totalMemory();
        long freeBytes = runtime.freeMemory();
        long usedBytes = totalBytes - freeBytes;
        long availableBytes = Math.max(0L, maxBytes - usedBytes);

        long mb = 1024L * 1024L;
        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();

        return new SystemSnapshot(
                System.getProperty("os.name", "Unknown OS"),
                System.getProperty("os.version", ""),
                System.getProperty("os.arch", ""),
                System.getProperty("java.version", "17"),
                usedBytes / mb,
                availableBytes / mb,
                maxBytes / mb,
                runtime.availableProcessors(),
                DateTimeUtil.formatDuration(uptimeMs)
        );
    }

    public String getFormattedSummary() {
        SystemSnapshot s = getSnapshot();
        return String.format(
                "System Status:\n"
                        + "• OS: %s (%s, %s)\n"
                        + "• Java Version: %s\n"
                        + "• Processors: %d cores\n"
                        + "• Memory: %d MB used / %d MB available (Max %d MB)\n"
                        + "• App Uptime: %s",
                s.osName(), s.osVersion(), s.osArch(),
                s.javaVersion(),
                s.processors(),
                s.usedMemoryMb(), s.availableMemoryMb(), s.maxMemoryMb(),
                s.uptimeFormatted()
        );
    }
}
