package com.guardiansOTG;
import java.lang.management.ManagementFactory;
import java.time.Instant;
import com.sun.management.OperatingSystemMXBean;

import java.io.File;

public class MetricsCollector {


    public SystemMetrics collectMetrics(){
        File root = new File("C:\\");
        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        double systemCpu = osBean.getCpuLoad();

        long totalMemory = osBean.getTotalMemorySize();
        long freeSystemMemory = osBean.getFreeMemorySize();

        long totalDisk = root.getTotalSpace();
        long freeSystemDisk = root.getUsableSpace();

        SystemMetrics metrics = new SystemMetrics();
        metrics.setCpuUsage(systemCpu);
        metrics.setFreeMemory(freeSystemMemory);
        metrics.setFreeDisk(freeSystemDisk);
        metrics.setTotalMemory(totalMemory);
        metrics.setTotalDisk(totalDisk);
        metrics.setTimestamp(Instant.now());

        return metrics;
    }
}
