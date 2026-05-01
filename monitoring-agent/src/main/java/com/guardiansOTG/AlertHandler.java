package com.guardiansOTG;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class AlertHandler implements Runnable{
    private InetAddress ipServer;
    private int portServer;
    private SystemMetrics metrics;

    public AlertHandler(InetAddress serverIp, int tcpPort, SystemMetrics metrics) {
        this.ipServer = serverIp;
        this.portServer = tcpPort;
        this.metrics = metrics;
    }

    @Override
    public void run(){
        try(Socket socket = new Socket(ipServer, portServer);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)){
                String alertMessage = "ALERTE : " + metrics.toJson();
                out.println(alertMessage);

            }catch (Exception e) {
            System.err.println("Erreur dans le thread d'alerte TCP : " + e.getMessage());
        }
    }

    
}
