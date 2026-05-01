package com.guardiansOTG;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class MetricsSenderUDP {
    private DatagramSocket datagramSocket;
    private InetAddress ipServer;
    private int portServer;

    public MetricsSenderUDP(DatagramSocket datagramSocket, InetAddress ipServer, int portServer){
        this.datagramSocket = datagramSocket;
        this.ipServer = ipServer;
        this.portServer = portServer;
    }

    public void sendMetricsUDP(SystemMetrics metrics){
        try{
            String jsonMetrics = metrics.toJson();
            byte[] buffer = jsonMetrics.getBytes();

            DatagramPacket paquet = new DatagramPacket(buffer, buffer.length, ipServer, portServer);

            datagramSocket.send(paquet);
        } catch(Exception e){
            System.err.println("Erreur d'envoi UDP : " + e.getMessage());
        }
        
        

    }
    
}
