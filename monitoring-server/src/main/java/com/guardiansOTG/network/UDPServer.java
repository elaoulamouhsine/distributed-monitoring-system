package com.guardiansOTG.network;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.time.Instant;

import com.guardiansOTG.SystemMetrics;
import com.guardiansOTG.manager.AgentsManager;

public class UDPServer implements Runnable {

    private int port;
    private AgentsManager manager;
    private boolean isRunning;
    private DatagramSocket socket;

    public UDPServer(int port, AgentsManager manager) {
        this.port = port;
        this.manager = manager;
        this.isRunning = true;
    }

    private void processData(String dataStr) {
        try {
            String cleanData = dataStr.replaceAll("[{}\"\\s]", "");             
            String[] pairs = cleanData.split(","); 
            SystemMetrics metrics = new SystemMetrics();
            int idAgent = -1;

            for (String pair : pairs) {
                int separator = pair.indexOf(':'); 
                if (separator == -1) continue;

                String key = pair.substring(0, separator);
                String value = pair.substring(separator + 1);

                switch (key) {
                    case "idAgent":
                        idAgent = Integer.parseInt(value);
                        metrics.setIdAgent(idAgent);
                        break;
                    case "cpuUsage":
                        metrics.setCpuUsage(Double.parseDouble(value));
                        break;
                    case "totalMemory": // ADDED
                        metrics.setTotalMemory(Long.parseLong(value));
                        break;
                    case "freeMemory":
                        metrics.setFreeMemory(Long.parseLong(value));
                        break;
                    case "totalDisk": // ADDED
                        metrics.setTotalDisk(Long.parseLong(value));
                        break;
                    case "freeDisk":
                        metrics.setFreeDisk(Long.parseLong(value));
                        break;
                    case "timestamp":
                        metrics.setTimestamp(Instant.parse(value));
                        break;
                }
            }

            if (this.manager != null && idAgent != -1) {
                this.manager.updateMetrics(idAgent, metrics);
            }
        } catch (Exception e) {
            System.err.println("[UDP Server] Error parsing: " + e.getMessage());
        }
    }

    public void stopServer() {
        this.isRunning = false;
        if (this.socket != null && !this.socket.isClosed()) {
            this.socket.close();
            System.out.println("[UDP Server] Server stopped.");
        }
    }

    @Override
    public void run() {
        try {
            this.socket = new DatagramSocket(this.port);
            System.out.println("[UDP Server] Server listening on port : " + this.port);
            byte[] buffer = new byte[1024];
            while (this.isRunning) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                this.socket.receive(packet);
                String receivedData = new String(packet.getData(), 0, packet.getLength());
                processData(receivedData);
            }
        } catch (Exception e) {
            if (this.isRunning) {
                System.err.println("[UDP Server] Error : " + e.getMessage());
            }
        } finally {
            stopServer();
        }
    }
}