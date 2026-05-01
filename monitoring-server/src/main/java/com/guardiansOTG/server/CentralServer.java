package com.guardiansOTG.server;

import com.guardiansOTG.network.TCPServer;
import com.guardiansOTG.network.UDPServer;
import com.guardiansOTG.manager.AgentsManager;

public class CentralServer {

    private int udpPort;
    private int tcpPort;
    private boolean isRunning;

    private AgentsManager manager;
    private UDPServer udpServer;
    private TCPServer tcpServer;

    public CentralServer(int udpPort, int tcpPort) {
        this.udpPort = udpPort;
        this.tcpPort = tcpPort;
        this.isRunning = false;
        this.manager = new AgentsManager();
    }

    public void start() {
        if (isRunning)
            return;

        System.out.println("Central server is running");
        this.udpServer = new UDPServer(udpPort, manager);
        this.tcpServer = new TCPServer(tcpPort, manager);

        Thread udpThread = new Thread(udpServer, "UDP server thread");
        Thread tcpThread = new Thread(tcpServer, "TCP server thread");
        udpThread.start();
        tcpThread.start();
        this.isRunning = true;
        System.out.println("[CENTRAL SERVER] UDP and TCP servers are working");
    }

    public void stop() {
        System.out.println("[CENTRAL SERVER] stopping all servers");
        udpServer.stopServer();
        tcpServer.stopServer();
        this.isRunning = false;
        System.out.println("[CENTRAL SERVER] servers stopped");
    }
    public static void main(String[] args) {
        CentralServer server = new CentralServer(5000, 5001);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
        }));
        server.start();
        System.out.println("[CENTRAL SERVER] waiting for agents to connect\n");
    }
}