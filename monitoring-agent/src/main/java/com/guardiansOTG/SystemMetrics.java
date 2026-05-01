package com.guardiansOTG;
import java.time.Instant;

public class SystemMetrics {
    private double cpuUsage;
    private long totalMemory;
    private long freeMemory;
    private long totalDisk;
    private long freeDisk;
    private Instant timestamp;

    public void toCsv(){}

    public String toJson(){
        return String.format(
            "{\"cpuUsage\":%.2f, \"freeMemory\":%d, \"freeDisk\":%d, \"timestamp\":\"%s\"}",
            cpuUsage, freeMemory, freeDisk, timestamp.toString()
        );
    }

    public double getCpuUsage() {
        return cpuUsage;
    }

    public long getTotalMemory() {
        return totalMemory;
    }

    public long getTotalDisk() {
        return totalDisk;
    }

    public long getFreeMemory() {
        return freeMemory;
    }

    public long getFreeDisk() {
        return freeDisk;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public void setFreeMemory(long freeMemory) {
        this.freeMemory = freeMemory;
    }

    public void setFreeDisk(long freeDisk) {
        this.freeDisk = freeDisk;
    }

    public void setTotalMemory(long totalMemory) {
        this.totalMemory = totalMemory;
    }

    public void setTotalDisk(long totalDisk) {
        this.totalDisk = totalDisk;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
