package com.guardiansOTG;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class Agent {

    private int idAgent;
    private String nameAgent;
    private InetAddress ipAgent;
    private int portAgent;
    private String state;


    private MetricsCollector collector;
    private MetricsSenderUDP udpSender;
    private Alert alertManager;
    private ScheduledExecutorService scheduler;

    public Agent(int idAgent, String nameAgent, String serverIp, int udpPort, int tcpPort) throws Exception {
        this.idAgent = idAgent;
        this.nameAgent = nameAgent;
        this.ipAgent = InetAddress.getLocalHost();
        this.state = "INITIALIZED";

        this.collector = new MetricsCollector();

        InetAddress ipServer = InetAddress.getByName(serverIp);
        DatagramSocket socket = new DatagramSocket();

        this.udpSender = new MetricsSenderUDP(socket, ipServer, udpPort);
        this.alertManager = new Alert(ipServer, tcpPort);
    }

    public Agent(int idAgent, String nameAgent) {
        this.idAgent = idAgent;
        this.nameAgent = nameAgent;
        this.state = "NON-REGISTERED"; 
    }

    public void start(){

        this.state = "RUNNING";
        System.out.println("Démarrage de l'agent " + nameAgent + " (" + idAgent + ")...");
        
        scheduler = Executors.newScheduledThreadPool(1);

        Runnable task = () -> {
            try {
                SystemMetrics metrics = collector.collectMetrics();
                metrics.setIdAgent(this.idAgent);

                udpSender.sendMetricsUDP(metrics);
                alertManager.sendMetricsTCP(metrics);

            } catch (Exception e) {
                System.err.println("Erreur critique dans la boucle de l'agent : " + e.getMessage());
            }
        };
        scheduler.scheduleAtFixedRate(task, 0, 3, TimeUnit.SECONDS);
    }

    public void stop(){
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            this.state = "STOPPED";
            System.out.println("Agent " + idAgent + " arrêté proprement.");
        }
    }

    public void configure(){}

    public int getIdAgent(){
        return this.idAgent;
    }

    public String getNameAgent(){
        return this.nameAgent;
    }

    public InetAddress getIpAddress(){
        return this.ipAgent;
    }

    public int getPortAgent(){
        return this.portAgent;
    }

    public String getState(){
        return this.state;
    }

    public void setIdAgent(int id){
        this.idAgent = id;
    }

    public void setNameAgent(String name){
        this.nameAgent = name;
    }

    public void setIpAddress(InetAddress address){
        this.ipAgent = address;
    }

    public void setPortAgent(int port){
        this.portAgent = port;
    }

    public void setState(String state){
        this.state = state;
    }


    public static void main(String[] args){

        try {
            Agent agent = new Agent(123, "PC-Dev-Local", "127.0.0.1", 9999, 8888);
            agent.start();
            
            
        } catch (Exception e) {
            e.printStackTrace();
        }

        
    
}
}
