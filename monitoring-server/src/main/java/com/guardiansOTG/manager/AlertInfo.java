package com.guardiansOTG.manager;

import java.time.Instant;
import com.guardiansOTG.SystemMetrics;

public class AlertInfo {
    private int idAgent;
    private SystemMetrics triggerMetrics;
    private String message;
    private Instant alertTimestamp;

    public AlertInfo(int idAgent, SystemMetrics metrics, String message) {
        this.idAgent = idAgent;
        this.triggerMetrics = metrics;
        this.message = message;
        this.alertTimestamp = Instant.now();
    }

    public int getIdAgent() { return idAgent; }
    public SystemMetrics getTriggerMetrics() { return triggerMetrics; }
    public String getMessage() { return message; }
    public Instant getAlertTimestamp() { return alertTimestamp; }
}