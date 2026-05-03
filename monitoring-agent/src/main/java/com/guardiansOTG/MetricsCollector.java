package com.guardiansOTG;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.time.Instant;

import com.sun.management.OperatingSystemMXBean;

public class MetricsCollector {


    public SystemMetrics collectMetrics() {
        // File.listRoots()[0] is the most portable way (works on Mac, Linux, and Windows)
        File root = File.listRoots()[0]; 
        
        // On Mac, this will correctly point to "/"
        long totalDisk = root.getTotalSpace();
        long freeDisk = root.getUsableSpace();

        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        SystemMetrics metrics = new SystemMetrics();
        metrics.setCpuUsage(osBean.getCpuLoad());
        metrics.setTotalMemory(osBean.getTotalMemorySize());
        metrics.setFreeMemory(osBean.getFreeMemorySize());
        metrics.setTotalDisk(totalDisk);
        metrics.setFreeDisk(freeDisk);
        metrics.setTimestamp(Instant.now());

        return metrics;
    }
}
