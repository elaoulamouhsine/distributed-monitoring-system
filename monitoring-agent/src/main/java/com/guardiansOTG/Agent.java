package com.guardiansOTG;

import java.net.InetAddress;

public class Agent {
    private String idAgent;
    private String nameAgent;
    private InetAddress ipAgent; 

    public Agent(String id, String name) {
        this.idAgent = id;
        this.nameAgent = name;
        try {
            this.ipAgent = InetAddress.getLocalHost();
        } catch (Exception e) {
            System.err.println("Impossible de récupérer l'IP locale.");
        }
    }

    public void start(String serverIpStr, int udpPort, int tcpPort) {
        try {
            InetAddress serverIp = InetAddress.getByName(serverIpStr);

            MetricsCollector collector = new MetricsCollector();
            Alert alertSystem = new Alert(serverIp, tcpPort);

            MetricsSenderUDP sender = new MetricsSenderUDP(serverIp, udpPort, collector, alertSystem);
            
            sender.run(); 

        } catch (Exception e) {
            System.err.println("Erreur de configuration de l'Agent : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Agent monAgent = new Agent("Agent-01", "PC-Production");
        monAgent.start("127.0.0.1", 9999, 8888); 
    }
}