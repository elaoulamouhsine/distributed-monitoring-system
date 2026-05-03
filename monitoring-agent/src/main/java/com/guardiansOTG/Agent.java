package com.guardiansOTG;

import java.net.InetAddress;

public class Agent {
    
    // 1. L'ID est maintenant un entier
    private int idAgent;
    private String nameAgent;
    private InetAddress ipAgent; 
    
    // 2. L'état pour l'auto-découverte dans le Manager
    private String state;

    // Constructeur unique, léger (sécurisé pour le Serveur et le Client)
    public Agent(int id, String name) {
        this.idAgent = id;
        this.nameAgent = name;
        this.state = "NON_REGISTERED";
    }

    // --- GETTERS ET SETTERS INDISPENSABLES ---
    public int getIdAgent() { return idAgent; }
    public String getNameAgent() { return nameAgent; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    // --- LOGIQUE RÉSEAU DU CLIENT ---
    public void start(String serverIpStr, int udpPort, int tcpPort) {
        try {
            this.ipAgent = InetAddress.getLocalHost();
            InetAddress serverIp = InetAddress.getByName(serverIpStr);

            // 3. On passe l'ID de l'Agent au MetricsCollector !
            MetricsCollector collector = new MetricsCollector();
            Alert alertSystem = new Alert(serverIp, tcpPort);

            MetricsSenderUDP sender = new MetricsSenderUDP(this.idAgent, serverIp, udpPort, collector, alertSystem);
            
            sender.run(); 

        } catch (Exception e) {
            System.err.println("Erreur de configuration de l'Agent : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // L'ID est un int, et on pointe vers les ports 5000 et 5001 de ton CentralServer
        int id = (args.length > 0) ? Integer.parseInt(args[0]) : 1;
        String name = (args.length > 1) ? args[1] : "Agent-" + id;

        System.out.println("Starting Agent: " + name + " (ID: " + id + ")");
        Agent agent = new Agent(id, name);
        agent.start("127.0.0.1", 5000, 5001); 
    }
}