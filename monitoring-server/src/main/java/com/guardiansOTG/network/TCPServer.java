package com.guardiansOTG.network;
import com.guardiansOTG.manager.AgentsManager;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer implements Runnable {

    private int port;
    private AgentsManager manager;
    private volatile boolean isRunning;
    private ServerSocket serverSocket;

    public TCPServer(int port, AgentsManager manager) {
        this.port = port;
        this.manager = manager;
        this.isRunning = true;
    }

    @Override
    public void run() {
        try {
            this.serverSocket = new ServerSocket(this.port);
            System.out.println("[TCP Server] Server is listening on port : " + this.port);
            while (this.isRunning) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[TCP Server] New connection from " + clientSocket.getInetAddress());
                Thread handlerThread = new Thread(new TCPHandler(clientSocket, manager));
                handlerThread.start();
            }
        } catch (Exception e) {
            if (this.isRunning) {
                System.err.println("[TCP Server] Error " + e.getMessage());
            }
        } finally {
            stopServer();
        }
    }

    public void stopServer() {
        this.isRunning = false;
        try {
            if (this.serverSocket != null && !this.serverSocket.isClosed()) {
                this.serverSocket.close();
                System.out.println("[TCP Server] Server stopped.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}