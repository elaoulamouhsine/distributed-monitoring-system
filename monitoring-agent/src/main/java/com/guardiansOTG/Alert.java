package com.guardiansOTG;
import java.net.InetAddress;

public class Alert {
    private double maxCPU = 0.9;
    private double maxMemory = 0.01;
    private double maxDisk = 0.01;
    private InetAddress ipServer;
    private int portServer;


    public Alert(InetAddress ipServer, int portServer){
        this.ipServer = ipServer;
        this.portServer = portServer;
    }

    public boolean isExceeded(SystemMetrics metrics){
        return metrics.getCpuUsage() > maxCPU || 
               metrics.getFreeMemory() < metrics.getTotalMemory()*maxMemory || 
               metrics.getFreeDisk() > metrics.getTotalDisk()*maxDisk;
    }

    public void sendMetricsTCP(SystemMetrics metrics){
        if (isExceeded(metrics)){
            AlertHandler handler = new AlertHandler(ipServer, portServer, metrics);

            Thread alertThread = new Thread(handler);

            alertThread.start();
        }
    }

    public double getMaxCPU() {
        return maxCPU;
    }

    public double getMaxMemory() {
        return maxMemory;
    }

    public double getMaxDisk() {
        return maxDisk;
    }

    public void setMaxCPU(double maxCPU) {
        this.maxCPU = maxCPU;
    }

    public void setMaxMemory(double maxMemory) {
        this.maxMemory = maxMemory;
    }

    public void setMaxDisk(double maxDisk) {
        this.maxDisk = maxDisk;
    }
}
