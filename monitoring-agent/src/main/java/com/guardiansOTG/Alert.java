package com.guardiansOTG;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class Alert {
    private double maxCPU = 0.95;
    private double maxMemory = 0.02;
    private double maxDisk = 0.01;
    
    private InetAddress ipServer;
    private int portServer;

    public Alert(InetAddress ipServer, int portServer) {
        this.ipServer = ipServer;
        this.portServer = portServer;
    }

    public boolean isExceeded(SystemMetrics metrics) {
        boolean cpuAlert = metrics.getCpuUsage() > maxCPU;
        boolean memAlert = metrics.getFreeMemory() < (metrics.getTotalMemory() * maxMemory);
        boolean diskAlert = metrics.getFreeDisk() < (metrics.getTotalDisk() * maxDisk);

        return cpuAlert || memAlert || diskAlert;
    }

    public void sendMetricsTCP(SystemMetrics metrics) {
        if (isExceeded(metrics)) {
            
            try (Socket socket = new Socket(ipServer, portServer);
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
                 
                String alertMessage = "ALERTE CRITIQUE : " + metrics.toJson();
                out.println(alertMessage);
                
            } catch (IOException e) {
                System.err.println("[ALERTE] Impossible de joindre le serveur TCP : " + e.getMessage());
            }
        }
    }

    
    public double getMaxCPU() { return maxCPU; }
    public double getMaxMemory() { return maxMemory; }
    public double getMaxDisk() { return maxDisk; }
    public void setMaxCPU(double maxCPU) { this.maxCPU = maxCPU; }
    public void setMaxMemory(double maxMemory) { this.maxMemory = maxMemory; }
    public void setMaxDisk(double maxDisk) { this.maxDisk = maxDisk; }
}