package com.guardiansOTG.manager;

import java.util.ArrayList;
import java.util.List;
import com.guardiansOTG.SystemMetrics;

public class MetricsHistory {

    private List<SystemMetrics> history;

    public MetricsHistory() {
        this.history = new ArrayList<>();
    }

    public synchronized void addMetric(SystemMetrics metric) {
        this.history.add(metric);
    }

    public synchronized List<SystemMetrics> getFullHistory() {
        return new ArrayList<>(this.history);
    }

    public synchronized double calculateAverageCpu() {
        if (this.history.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (SystemMetrics metric : this.history) {
            sum += metric.getCpuUsage();
        }
        return sum / this.history.size();
    }

    public synchronized double getMaxMemoryUsage() {
        if (this.history.isEmpty()) {
            return 0.0;
        }
        double maxRamUsage = 0.0;
        for (SystemMetrics metric : this.history) {
            if (metric.getTotalMemory() > 0) {
                long usedMemory = metric.getTotalMemory() - metric.getFreeMemory();                
                double usagePercentage = (double) usedMemory / metric.getTotalMemory();
                
                if (usagePercentage > maxRamUsage) {
                    maxRamUsage = usagePercentage;
                }
            }
        }
        return maxRamUsage;
    }
}