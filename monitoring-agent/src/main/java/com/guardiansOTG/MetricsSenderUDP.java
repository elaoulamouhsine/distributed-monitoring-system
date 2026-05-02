package com.guardiansOTG;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class MetricsSenderUDP implements Runnable {
    
    private InetAddress ipServer;
    private int portServer;
    private MetricsCollector collector;
    private Alert alertSystem;
    private DatagramSocket socket;
    private boolean running;
    private int idAgent;

    public MetricsSenderUDP( int idAgent, InetAddress ipServer, int portServer, MetricsCollector collector, Alert alertSystem) {
        this.idAgent = idAgent;
        this.ipServer = ipServer;
        this.portServer = portServer;
        this.collector = collector;
        this.alertSystem = alertSystem;
        this.running = true;
        
        try {
            this.socket = new DatagramSocket();
        } catch (Exception e) {
            System.err.println("Erreur création Socket UDP : " + e.getMessage());
        }
    }

    @Override
    public void run() {
        System.out.println("Agent démarré. Envoi UDP en cours vers " + ipServer.getHostAddress() + ":" + portServer);
        
        while (running && socket != null) {
            try {
                SystemMetrics metrics = collector.collectMetrics();
                metrics.setIdAgent(this.idAgent);
                String jsonData = metrics.toJson();
                byte[] buffer = jsonData.getBytes();
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length, ipServer, portServer);

                socket.send(packet);
                System.out.println("Envoi UDP : " + jsonData);
                
                alertSystem.sendMetricsTCP(metrics);

                Thread.sleep(3000);
                
            } catch (Exception e) {
                System.err.println("Erreur lors du cycle de l'agent : " + e.getMessage());
            }
        }
    }
}