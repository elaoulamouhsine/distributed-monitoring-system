package com.guardiansOTG.server;

import com.guardiansOTG.manager.AgentsManager;
import com.guardiansOTG.network.TCPServer;
import com.guardiansOTG.network.UDPServer;

public class CentralServer {

    private int udpPort;
    private int tcpPort;
    private int apiPort;
    private boolean isRunning;

    private AgentsManager manager;
    private UDPServer udpServer;
    private TCPServer tcpServer;
    private APIServer apiServer;

    public CentralServer(int udpPort, int tcpPort, int apiPort) {
        this.udpPort = udpPort;
        this.tcpPort = tcpPort;
        this.apiPort = apiPort;
        this.isRunning = false;
        this.manager = new AgentsManager();
    }

    public void start() {
        if (isRunning)
            return;

        System.out.println("Central server is running");
        this.udpServer = new UDPServer(udpPort, manager);
        this.tcpServer = new TCPServer(tcpPort, manager);
        this.apiServer = new APIServer(apiPort, manager);

        Thread udpThread = new Thread(udpServer, "UDP server thread");
        Thread tcpThread = new Thread(tcpServer, "TCP server thread");
        udpThread.start();
        tcpThread.start();
        
        try {
            apiServer.start();
        } catch (Exception e) {
            System.err.println("[CENTRAL SERVER] Error starting API server: " + e.getMessage());
        }
        
        this.isRunning = true;
        System.out.println("[CENTRAL SERVER] UDP and TCP servers are working");
    }

    public void stop() {
        System.out.println("[CENTRAL SERVER] stopping all servers");
        udpServer.stopServer();
        tcpServer.stopServer();
        apiServer.stop();
        this.isRunning = false;
        System.out.println("[CENTRAL SERVER] servers stopped");
    }
    public static void main(String[] args) {
        CentralServer server = new CentralServer(5000, 5001, 8080);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
        }));
        server.start();
        System.out.println("[CENTRAL SERVER] waiting for agents to connect\n");
    }
}